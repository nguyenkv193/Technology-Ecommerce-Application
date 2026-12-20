"""Build TF-IDF documents without modifying storefront data."""
import html
import re
import unicodedata

from app.models.schemas import ProductFeatureItem


FIELDS = {
    "ram": "ram", "dung_luong_ram": "ram", "bo_nho_ram": "ram",
    "bo_nho_trong": "storage", "dung_luong_luu_tru": "storage", "o_cung": "storage",
    "dung_luong_pin": "battery", "tan_so_quet": "refresh_rate",
    "chip": "cpu", "chip_xu_ly_cpu": "cpu", "bo_vi_xu_ly": "cpu",
    "card_do_hoa": "gpu", "nhan_do_hoa_gpu": "gpu",
    "kich_thuoc_man_hinh": "screen_size", "do_phan_giai": "resolution",
    "kieu_ket_noi": "connection", "chuan_ket_noi": "connection", "ket_noi": "connection",
}
SKIP = {"thuong_hieu", "thoi_gian_bao_hanh", "xuat_xu_thuong_hieu", "xuat_xu_made_in"}
EMPTY = {"", "n_a", "null", "dang_cap_nhat", "chua_cap_nhat", "khong_ro"}
DISPLAY = {"dien_thoai", "laptop", "may_tinh_bang", "man_hinh", "dong_ho_thong_minh",
           "may_doc_sach", "tivi_dau_thu"}


def _clean(text: str) -> str:
    text = unicodedata.normalize("NFC", html.unescape(text)).casefold()
    text = re.sub(r"<[^>]+>", " ", text)
    text = re.sub(r"\bwi[-‑ ]?fi\s*(\d+[a-z]*)?\b", r"wifi\1", text)
    text = re.sub(r"\b(rtx|gtx|rx)\s*(\d{3,4})\b", r"\1_\2", text)
    text = re.sub(r"\b(\d{1,3})[.,](\d{3})(?=\s*mah\b)", r"\1\2", text)
    text = re.sub(r"(?<=\d)\s*\|\s*(?=(?:gb|mah)\b)", "", text)
    text = re.sub(r"\b(\d+)[.,](\d+)(?=\s*(?:inch|ghz|mm|kg|wh|v|w)\b)", r"\1p\2", text)
    text = re.sub(r"(?<=\d)\s+(gb|tb|mb|mah|[gm]?hz|inch|mm|kg|wh|v|w|mp|dpi|ppm)\b", r"\1", text)
    return " ".join(text.split())


def _key(text: str) -> str:
    folded = unicodedata.normalize("NFD", text.replace("đ", "d"))
    return re.sub("[^a-z0-9]+", "_", "".join(c for c in folded if not unicodedata.combining(c))).strip("_")


def product_document(product: ProductFeatureItem) -> str:
    category = _key(_clean(product.category))
    brand = _key(_clean(product.brand))
    name = _clean(product.name)
    description = _clean(product.description).replace("sản phẩm công nghệ chính hãng chất lượng cao", "")
    if description.startswith(name):
        description = description[len(name):].lstrip(" .:-–")
    features = set()
    if category not in EMPTY:
        features.add(f"category_{category}")
    if brand not in EMPTY:
        features.add(f"brand_{brand}")
    values = set()
    for attribute in product.attributes:
        label = _key(_clean(attribute.get("name", "")))
        value = _clean(attribute.get("value", ""))
        token = _key(value)
        if label in EMPTY | SKIP or token in EMPTY:
            continue
        field = FIELDS.get(label, label)
        if field in {"battery", "refresh_rate"} and value.isdecimal():
            continue  # No explicit unit in the source.
        if field == "battery":
            for capacity in re.findall(r"\b\d+(?:p\d+)?(?:mah|wh)\b", value):
                features.add(f"battery_{capacity}")
        if field == "cpu" and label == "chip" and category not in DISPLAY:
            field = label
        # Retain unknown specifications as text, without treating prose as a single feature.
        values.add(value)
        if len(token) <= 48:
            features.add(f"{field}_{token}")
        if field in {"ram", "storage", "ssd"}:
            capacity = re.match(r"\d+(?:gb|tb)\b", value)
            if capacity:
                features.add(f"{field}_{capacity.group()}")
        if field == "gpu":
            for gpu in re.findall(r"\b(?:rtx|gtx|rx)_\d{3,4}\b", value):
                features.add(f"gpu_{gpu}")
        if category in DISPLAY and ("man_hinh" in label or field in {"screen_size", "refresh_rate"}):
            for unit in re.findall(r"\b\d+(?:p\d+)?(?:inch|hz)\b", value):
                prefix = "screen_size" if unit.endswith("inch") else "refresh_rate"
                features.add(f"{prefix}_{unit}")
    return " ".join([name, description, *sorted(values), *sorted(features)])
