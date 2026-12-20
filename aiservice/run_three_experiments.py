import argparse
import json
import math
import random
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path

from app.models.schemas import (
    ProductFeatureItem,
    TrainingInteractionItem,
    UserInteractionItem,
)
from app.services.content_based_recommender import ContentBasedRecommender
from app.services.item_based_collaborative_recommender import (
    ItemBasedCollaborativeRecommender,
)


def parse_iso_datetime(value: str | datetime) -> datetime:
    dt = value if isinstance(value, datetime) else datetime.fromisoformat(value)
    if dt.tzinfo is None:
        dt = dt.replace(tzinfo=timezone.utc)
    return dt


def compute_metrics(recommended_ids: list[int], relevant_ids: set[int], k: int) -> tuple[float, float, float]:
    top_k = recommended_ids[:k]
    hits = [1 if product_id in relevant_ids else 0 for product_id in top_k]
    hit_count = sum(hits)
    precision = hit_count / k
    recall = hit_count / len(relevant_ids) if relevant_ids else 0.0
    dcg = sum(hit / math.log2(rank + 2) for rank, hit in enumerate(hits))
    ideal_hits = min(k, len(relevant_ids))
    idcg = sum(1.0 / math.log2(rank + 2) for rank in range(ideal_hits))
    ndcg = dcg / idcg if idcg else 0.0
    return precision, recall, ndcg


def load_benchmark(dataset_path: Path):
    with open(dataset_path, "r", encoding="utf-8") as f:
        raw = json.load(f)
    products = [ProductFeatureItem.model_validate(p) for p in raw["products"]]
    interactions = [
        TrainingInteractionItem(
            userId=i["userId"],
            productId=i["productId"],
            score=i["score"],
            lastInteractedAt=parse_iso_datetime(i["lastInteractedAt"]),
        )
        for i in raw["interactions"]
    ]
    timestamps = sorted(item.last_interacted_at for item in interactions)
    cutoff_index = max(0, min(len(timestamps) - 2, int(len(timestamps) * 0.8) - 1))
    cutoff = timestamps[cutoff_index]

    product_ids = {p.id for p in products}
    raw_train = [i for i in interactions if i.last_interacted_at <= cutoff and i.product_id in product_ids]
    test = [i for i in interactions if i.last_interacted_at > cutoff and i.product_id in product_ids]

    test_pairs = {(i.user_id, i.product_id) for i in test}
    train = [i for i in raw_train if (i.user_id, i.product_id) not in test_pairs]

    return products, train, test, cutoff


def evaluate_models_at_k(
    content_model: ContentBasedRecommender,
    collaborative_model: ItemBasedCollaborativeRecommender,
    train_by_user: dict[int, list[TrainingInteractionItem]],
    test_by_user: dict[int, list[TrainingInteractionItem]],
    user_ids: list[int],
    k: int,
    new_item_ids: set[int] | None = None,
) -> dict[str, dict[str, float]]:
    sums = {
        "content_based": [0.0, 0.0, 0.0],
        "collaborative": [0.0, 0.0, 0.0],
    }
    recommended_new_items: dict[str, set[int]] = {
        "content_based": set(),
        "collaborative": set(),
    }

    for uid in user_ids:
        train_items = train_by_user.get(uid, [])
        test_items = test_by_user.get(uid, [])
        if not test_items:
            continue
        relevant = {item.product_id for item in test_items}
        history = [UserInteractionItem(product_id=item.product_id, score=item.score) for item in train_items]

        if history:
            cb_recs = [item.product_id for item in content_model.recommend_for_user(history, k)]
            cf_recs = [item.product_id for item in collaborative_model.recommend_for_user(history, k)]
        else:
            cb_recs = []
            cf_recs = []

        for model_name, recs in [("content_based", cb_recs), ("collaborative", cf_recs)]:
            p, r, n = compute_metrics(recs, relevant, k)
            sums[model_name][0] += p
            sums[model_name][1] += r
            sums[model_name][2] += n
            if new_item_ids is not None:
                recommended_new_items[model_name].update(pid for pid in recs if pid in new_item_ids)

    total = len(user_ids)
    result = {}
    for model_name, vals in sums.items():
        entry = {
            f"precision@{k}": round(vals[0] / total, 6) if total else 0.0,
            f"recall@{k}": round(vals[1] / total, 6) if total else 0.0,
            f"ndcg@{k}": round(vals[2] / total, 6) if total else 0.0,
        }
        if new_item_ids is not None and len(new_item_ids) > 0:
            entry["new_item_coverage"] = round(len(recommended_new_items[model_name]) / len(new_item_ids), 6)
            entry["new_items_recommended"] = len(recommended_new_items[model_name])
        result[model_name] = entry
    return result


def main():
    base_dir = Path(__file__).resolve().parent
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset", type=Path, default=base_dir / "data" / "techstore_benchmark_v2.json")
    args = parser.parse_args()
    dataset_path = args.dataset
    mode = "normalized"
    output_path = base_dir / "data" / f"three_experiments_{dataset_path.stem}_{mode}.json"

    print(f"Loading dataset: {dataset_path}")
    products, full_train, full_test, cutoff = load_benchmark(dataset_path)

    full_train_by_user: dict[int, list[TrainingInteractionItem]] = defaultdict(list)
    full_test_by_user: dict[int, list[TrainingInteractionItem]] = defaultdict(list)
    for item in full_train:
        full_train_by_user[item.user_id].append(item)
    for item in full_test:
        full_test_by_user[item.user_id].append(item)

    all_eval_users = sorted(
        uid for uid in full_train_by_user if full_test_by_user.get(uid)
    )
    print(f"Products: {len(products)} | Full train: {len(full_train)} | Eval users: {len(all_eval_users)} | Cutoff: {cutoff.isoformat()}")

    # Fit Content-Based once on full catalog (catalog features don't change across sparsity/cold-start)
    cb_model = ContentBasedRecommender()
    cb_model.fit(products)

    # Fit full Collaborative model for Experiment 1
    cf_full = ItemBasedCollaborativeRecommender()
    cf_full.fit(products, full_train)

    results = {
        "dataset": str(dataset_path.name),
        "preprocessing": mode,
        "cutoff": cutoff.isoformat(),
        "products": len(products),
        "full_train_interactions": len(full_train),
        "full_test_interactions": sum(len(full_test_by_user[u]) for u in all_eval_users),
        "full_eval_users": len(all_eval_users),
        "experiment_1_full_data": {},
        "experiment_2_data_sparsity": [],
        "experiment_3_cold_start": [],
    }

    # ============================================================
    # Experiment 1: Full data at K = 5, 10, 20
    # ============================================================
    print("\n=== THUC NGHIEM 1: TOAN BO DU LIEU (K = 5, 10, 20) ===")
    for k in [5, 10, 20]:
        metrics = evaluate_models_at_k(
            cb_model, cf_full, full_train_by_user, full_test_by_user, all_eval_users, k
        )
        results["experiment_1_full_data"][f"k={k}"] = metrics
        cb_m, cf_m = metrics["content_based"], metrics["collaborative"]
        print(
            f"K={k:<2} | CBF: P={cb_m[f'precision@{k}']:.4f}, R={cb_m[f'recall@{k}']:.4f}, NDCG={cb_m[f'ndcg@{k}']:.4f} "
            f"| CF: P={cf_m[f'precision@{k}']:.4f}, R={cf_m[f'recall@{k}']:.4f}, NDCG={cf_m[f'ndcg@{k}']:.4f}"
        )

    # ============================================================
    # Experiment 2: Data sparsity (1%, 5%, 10%, 20%, 40%, 60%, 80%, 100%) at K = 10
    # ============================================================
    print("\n=== THUC NGHIEM 2: DU LIEU THUA (K = 10) ===")
    k = 10
    fractions = [0.01, 0.05, 0.10, 0.20, 0.40, 0.60, 0.80, 1.00]
    rng = random.Random(42)
    shuffled_train = list(full_train)
    rng.shuffle(shuffled_train)

    for frac in fractions:
        sample_size = max(1, int(len(shuffled_train) * frac))
        sub_train = shuffled_train[:sample_size]
        sub_train_by_user: dict[int, list[TrainingInteractionItem]] = defaultdict(list)
        for item in sub_train:
            sub_train_by_user[item.user_id].append(item)

        cf_sub = ItemBasedCollaborativeRecommender()
        cf_sub.fit(products, sub_train)

        active_users = [uid for uid in all_eval_users if sub_train_by_user.get(uid)]
        metrics_all = evaluate_models_at_k(
            cb_model, cf_sub, sub_train_by_user, full_test_by_user, all_eval_users, k
        )
        metrics_active = evaluate_models_at_k(
            cb_model, cf_sub, sub_train_by_user, full_test_by_user, active_users, k
        )

        entry = {
            "train_fraction": frac,
            "train_interactions": len(sub_train),
            "collaborative_item_pairs": int(cf_sub.similarity.nnz),
            "active_users": len(active_users),
            "metrics_all_users": metrics_all,
            "metrics_active_users": metrics_active,
        }
        results["experiment_2_data_sparsity"].append(entry)

        cb_a, cf_a = metrics_active["content_based"], metrics_active["collaborative"]
        cb_all, cf_all = metrics_all["content_based"], metrics_all["collaborative"]
        print(
            f"{int(frac*100):>3}% ({len(sub_train):>5} tx, {len(active_users):>4} active u) | "
            f"Active P@10 CBF={cb_a['precision@10']:.4f} CF={cf_a['precision@10']:.4f} "
            f"NDCG CBF={cb_a['ndcg@10']:.4f} CF={cf_a['ndcg@10']:.4f} | "
            f"All NDCG CBF={cb_all['ndcg@10']:.4f} CF={cf_all['ndcg@10']:.4f}"
        )

    # ============================================================
    # Experiment 3: Item Cold-Start (5%, 10%, 20%, 30% new products) at K = 10
    # ============================================================
    print("\n=== THUC NGHIEM 3: SAN PHAM MOI / ITEM COLD-START (K = 10) ===")
    product_ids_in_test = sorted({item.product_id for item in full_test})
    rng_cold = random.Random(42)
    shuffled_pids = list(product_ids_in_test)
    rng_cold.shuffle(shuffled_pids)

    for frac in [0.05, 0.10, 0.20, 0.30]:
        num_new = max(1, int(len(shuffled_pids) * frac))
        new_item_ids = set(shuffled_pids[:num_new])

        cold_train = [item for item in full_train if item.product_id not in new_item_ids]
        cold_train_by_user: dict[int, list[TrainingInteractionItem]] = defaultdict(list)
        for item in cold_train:
            cold_train_by_user[item.user_id].append(item)

        # Test set restricted to interactions with the new (unseen) products
        cold_test_by_user: dict[int, list[TrainingInteractionItem]] = defaultdict(list)
        for uid in all_eval_users:
            new_hits = [item for item in full_test_by_user[uid] if item.product_id in new_item_ids]
            if new_hits and cold_train_by_user.get(uid):
                cold_test_by_user[uid] = new_hits

        cold_eval_users = sorted(cold_test_by_user.keys())

        cf_cold = ItemBasedCollaborativeRecommender()
        cf_cold.fit(products, cold_train)

        metrics_cold = evaluate_models_at_k(
            cb_model,
            cf_cold,
            cold_train_by_user,
            cold_test_by_user,
            cold_eval_users,
            k,
            new_item_ids=new_item_ids,
        )

        entry = {
            "new_item_fraction": frac,
            "new_item_count": len(new_item_ids),
            "train_interactions_remaining": len(cold_train),
            "eval_users_with_new_item_test": len(cold_eval_users),
            "metrics": metrics_cold,
        }
        results["experiment_3_cold_start"].append(entry)

        cb_c, cf_c = metrics_cold["content_based"], metrics_cold["collaborative"]
        print(
            f"{int(frac*100):>2}% ({len(new_item_ids):>3} SP moi, {len(cold_eval_users):>4} u) | "
            f"CBF: P={cb_c['precision@10']:.4f}, R={cb_c['recall@10']:.4f}, NDCG={cb_c['ndcg@10']:.4f}, Cov={cb_c['new_item_coverage']*100:.1f}% "
            f"| CF: P={cf_c['precision@10']:.4f}, R={cf_c['recall@10']:.4f}, NDCG={cf_c['ndcg@10']:.4f}, Cov={cf_c['new_item_coverage']*100:.1f}%"
        )

    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)
    print(f"\nSaved all results to {output_path}")


if __name__ == "__main__":
    main()
