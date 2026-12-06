import argparse
import json
import random
import re
from datetime import datetime, timedelta, timezone
from pathlib import Path


def slugify(text: str) -> str:
    text = text.lower()
    text = re.sub(r"[^\w\s-]", "", text)
    return re.sub(r"[\s_-]+", "-", text).strip("-")


def parse_args():
    parser = argparse.ArgumentParser(description="Tạo tập dữ liệu benchmark quy mô lớn cho TechStore")
    parser.add_argument("--users", type=int, default=1200, help="Số lượng người dùng mô phỏng (mặc định: 1200)")
    parser.add_argument("--days", type=int, default=90, help="Khung thời gian lịch sử (ngày, mặc định: 90)")
    parser.add_argument(
        "--output",
        type=str,
        default="data/techstore_benchmark_large.json",
        help="Đường dẫn file kết quả xuất ra",
    )
    return parser.parse_args()


def main():
    args = parse_args()
    base_dir = Path(__file__).resolve().parent
    source_file = base_dir.parent / "scripts" / "scraper" / "bulk_cache.json"
    if not source_file.exists():
        source_file = base_dir.parent / "scripts" / "scraper" / "scraped_products.json"

    with open(source_file, "r", encoding="utf-8") as f:
        raw_products = json.load(f)

    # Standardize catalog products
    products = []
    category_id_map = {}
    current_cat_id = 1

    for idx, raw in enumerate(raw_products, start=1):
        cat_name = raw.get("category_name") or "Công nghệ"
        if cat_name not in category_id_map:
            category_id_map[cat_name] = current_cat_id
            current_cat_id += 1

        name = raw.get("name", f"Sản phẩm {idx}")
        slug = raw.get("slug") or slugify(name)
        if not slug:
            slug = f"product-{idx}"

        attrs = []
        raw_attrs = raw.get("attributes")
        if isinstance(raw_attrs, list):
            for a in raw_attrs:
                if isinstance(a, dict) and "name" in a and "value" in a:
                    attrs.append({"name": str(a["name"]), "value": str(a["value"])})

        products.append({
            "id": idx,
            "name": name,
            "slug": f"{slug}-{idx}",
            "categoryId": category_id_map[cat_name],
            "category": cat_name,
            "brand": raw.get("brand_name") or "Khác",
            "description": raw.get("description") or name,
            "attributes": attrs,
        })

    # Domain affinity clusters
    clusters = {
        "apple": [p["id"] for p in products if p["brand"] == "Apple" or any(k in p["name"].lower() for k in ["iphone", "macbook", "ipad", "airpods", "apple watch"])],
        "gaming": [p["id"] for p in products if any(k in (p["name"] + " " + p["description"]).lower() for k in ["gaming", "tuf", "nitro", "legion", "rog", "msi", "rtx", "chuột gaming", "bàn phím cơ"])],
        "office_laptop": [p["id"] for p in products if p["category"] == "Laptop" and p["brand"] in ["Dell", "HP", "Lenovo", "Acer"] and p["id"] not in [p["id"] for p in products if "gaming" in p["name"].lower()]],
        "accessories_audio": [p["id"] for p in products if any(k in (p["category"] + " " + p["name"]).lower() for k in ["tai nghe", "âm thanh", "loa", "sony", "jbl", "marshall", "tai nghe bluetooth", "cáp", "sạc", "chuột không dây"])],
        "smart_lifestyle": [p["id"] for p in products if any(k in (p["category"] + " " + p["name"]).lower() for k in ["đồng hồ", "dong ho", "garmin", "watch", "màn hình", "man hinh", "samsung"])],
    }

    all_ids = [p["id"] for p in products]
    for cname, pids in clusters.items():
        if len(pids) < 20:
            clusters[cname] = pids + random.sample(all_ids, 30)

    # Power-law popularity distribution for items (Pareto 80/20)
    item_popularity_weights = {}
    for p in products:
        # Boost products from top brands & categories
        boost = 1.0
        if p["brand"] in ["Apple", "ASUS", "Sony", "Dell", "Samsung"]:
            boost *= 2.5
        if p["category"] in ["Laptop", "Điện thoại"]:
            boost *= 1.8
        item_popularity_weights[p["id"]] = boost

    random.seed(42)
    start_date = datetime(2026, 1, 1, 8, 0, 0, tzinfo=timezone.utc)
    total_days = args.days
    cutoff_day = int(total_days * 0.8)

    interactions = []
    num_users = args.users
    cluster_keys = list(clusters.keys())

    for user_id in range(1, num_users + 1):
        primary_cluster = random.choice(cluster_keys)
        secondary_cluster = random.choice([k for k in cluster_keys if k != primary_cluster])

        primary_pool = clusters[primary_cluster]
        secondary_pool = clusters[secondary_cluster]

        # Each user has between 12 and 28 interactions across the timeline
        num_train = random.randint(10, 22)
        num_test = random.randint(3, 8)

        def sample_items(count: int, exclude: set[int]) -> list[int]:
            selected = []
            attempts = 0
            while len(selected) < count and attempts < 150:
                attempts += 1
                r = random.random()
                if r < 0.68:
                    cand = random.choice(primary_pool)
                elif r < 0.88:
                    cand = random.choice(secondary_pool)
                else:
                    cand = random.choice(all_ids)

                if cand not in exclude and cand not in selected:
                    # Apply Pareto probability filter
                    weight = item_popularity_weights.get(cand, 1.0)
                    if random.random() < min(1.0, weight / 4.0):
                        selected.append(cand)
            return selected

        train_item_ids = sample_items(num_train, set())
        test_item_ids = sample_items(num_test, set(train_item_ids))

        # Generate timestamps for train (day 0 to cutoff_day - 1)
        for prod_id in train_item_ids:
            day = random.randint(0, cutoff_day - 2)
            event_time = start_date + timedelta(
                days=day,
                hours=random.randint(8, 23),
                minutes=random.randint(0, 59),
                seconds=random.randint(0, 59),
            )
            score = random.choices([1.0, 3.0, 4.0, 5.0], weights=[0.40, 0.30, 0.15, 0.15], k=1)[0]
            interactions.append({
                "userId": user_id,
                "productId": prod_id,
                "score": score,
                "lastInteractedAt": event_time.isoformat(),
            })

        # Generate timestamps for test (cutoff_day to total_days)
        for prod_id in test_item_ids:
            day = random.randint(cutoff_day + 1, total_days)
            event_time = start_date + timedelta(
                days=day,
                hours=random.randint(8, 23),
                minutes=random.randint(0, 59),
                seconds=random.randint(0, 59),
            )
            score = random.choices([1.0, 3.0, 4.0, 5.0], weights=[0.30, 0.30, 0.20, 0.20], k=1)[0]
            interactions.append({
                "userId": user_id,
                "productId": prod_id,
                "score": score,
                "lastInteractedAt": event_time.isoformat(),
            })

    interactions.sort(key=lambda x: x["lastInteractedAt"])

    output_path = base_dir / args.output
    output_path.parent.mkdir(parents=True, exist_ok=True)

    dataset = {
        "dataset_name": "TechStore E-Commerce Technology Benchmark (Large-Scale)",
        "description": "Tập dữ liệu quy mô lớn chuẩn đối chiếu thực nghiệm 5 mô hình gợi ý sản phẩm công nghệ (Temporal split)",
        "created_at": datetime.now(timezone.utc).isoformat(),
        "total_products": len(products),
        "total_users": num_users,
        "total_interactions": len(interactions),
        "products": products,
        "interactions": interactions,
    }

    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(dataset, f, ensure_ascii=False, indent=2)

    sparsity = (1.0 - (len(interactions) / (len(products) * num_users))) * 100
    print(f"Generated large-scale benchmark dataset at {output_path}")
    print(f"- Total Products: {len(products)}")
    print(f"- Total Users: {num_users}")
    print(f"- Total Interactions: {len(interactions)}")
    print(f"- Matrix Sparsity: {sparsity:.2f}% (Chuẩn mật độ thực tế TMĐT)")


if __name__ == "__main__":
    main()
