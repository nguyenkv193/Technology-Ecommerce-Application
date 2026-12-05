import os
import zlib
import base64
import urllib.request
import time

diagrams_dir = r"d:\Technology-Ecommerce-Application\docs\diagrams"
os.makedirs(diagrams_dir, exist_ok=True)

CLASSIC_SKINPARAM = """!theme plain
skinparam backgroundColor #FFFFFF
skinparam shadowing false
skinparam defaultFontName "Arial"
skinparam defaultFontSize 13
skinparam actorStyle default

skinparam actor {
    BackgroundColor #FFFFFF
    BorderColor #000000
    FontColor #000000
    BorderThickness 1.2
    FontSize 13
}

skinparam usecase {
    BackgroundColor #FFFFFF
    BorderColor #000000
    FontColor #000000
    BorderThickness 1.2
    FontSize 13
    ArrowColor #000000
    ArrowFontColor #000000
}

skinparam rectangle {
    BackgroundColor #FFFFFF
    BorderColor #000000
    BorderThickness 1.2
    FontColor #000000
    roundcorner 0
    FontSize 13
    FontStyle bold
}

skinparam arrow {
    Color #000000
    FontColor #000000
    Thickness 1.1
}
"""

diagrams = {
    # 1. Phân hệ Xác thực & Tài khoản
    "usecase-auth": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Customer
actor :Customer: as Customer

' Ở GIỮA: System Boundary
rectangle "Phân hệ Xác thực & Quản lý Tài khoản" {{
    usecase "Đăng ký tài khoản" as UC_Reg
    usecase "Đăng nhập" as UC_Login
    usecase "Đăng nhập qua Google" as UC_LoginGoogle
    usecase "Cập nhật hồ sơ" as UC_Profile
    usecase "Đổi mật khẩu" as UC_Pass
    usecase "Quản lý sổ địa chỉ" as UC_Addr
}}

' BÊN PHẢI: Secondary System Actor
actor :<<Google Identity>>: as GoogleAuth

Customer --> UC_Reg
Customer --> UC_Login
Customer --> UC_Profile
Customer --> UC_Pass
Customer --> UC_Addr

UC_LoginGoogle ..> UC_Login : <<extend>>
UC_LoginGoogle <-- GoogleAuth

@enduml""",

    # 2. Phân hệ Catalog & Tìm kiếm
    "usecase-catalog": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Customer
actor :Customer: as Customer

' Ở GIỮA: System Boundary
rectangle "Phân hệ Catalog & Tìm kiếm thông minh" {{
    usecase "Xem danh mục" as UC_Cat
    usecase "Xem chi tiết sản phẩm" as UC_Detail
    usecase "Chọn biến thể cấu hình" as UC_Variant
    usecase "Tìm kiếm sản phẩm" as UC_Search
    usecase "Lọc theo giá & thương hiệu" as UC_Filter
}}

' BÊN PHẢI: Secondary System Actor
actor :<<Elasticsearch>>: as ES

Customer --> UC_Cat
Customer --> UC_Detail
Customer --> UC_Search

UC_Detail ..> UC_Variant : <<include>>
UC_Filter ..> UC_Search : <<extend>>
UC_Filter ..> UC_Cat : <<extend>>

UC_Search <-- ES

@enduml""",

    # 3. Phân hệ Mua sắm & Đơn hàng (Giống hệt 100% ảnh người dùng gửi)
    "usecase-order": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Customer
actor :Customer: as Customer

' Ở GIỮA: System Boundary
rectangle "Phân hệ Giỏ hàng, Đặt hàng & Thanh toán" {{
    usecase "Xem giỏ hàng" as UC_Cart
    usecase "Theo dõi đơn hàng" as UC_Track
    usecase "Đặt hàng" as UC_Order
    usecase "Kiểm tra tồn kho" as UC_Stock
    usecase "Chọn địa chỉ giao hàng" as UC_Addr
    usecase "Thanh toán" as UC_Pay
    usecase "Áp dụng mã giảm giá" as UC_Coupon
}}

' BÊN PHẢI: Secondary System Actor
actor :<<Payment Gateway>>: as VNPay

Customer --> UC_Cart
Customer --> UC_Track
Customer --> UC_Order

UC_Order ..> UC_Stock : <<include>>
UC_Order ..> UC_Addr : <<include>>
UC_Order ..> UC_Pay : <<include>>

UC_Coupon ..> UC_Order : <<extend>>

UC_Pay <-- VNPay

@enduml""",

    # 4. Phân hệ Gợi ý AI & Tương tác
    "usecase-ai": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Customer
actor :Customer: as Customer

' Ở GIỮA: System Boundary
rectangle "Phân hệ Gợi ý thông minh AI & Tương tác" {{
    usecase "Xem sản phẩm bán chạy" as UC_Best
    usecase "Xem sản phẩm tương tự" as UC_Similar
    usecase "Xem gợi ý dành riêng" as UC_Personal
    usecase "Ghi nhận hành vi ngầm" as UC_Behavior
    usecase "Yêu thích sản phẩm" as UC_Wishlist
    usecase "Đánh giá sao & nhận xét" as UC_Review
}}

' BÊN PHẢI: Secondary System Actor
actor :<<AI Service>>: as AISys

Customer --> UC_Best
Customer --> UC_Similar
Customer --> UC_Personal
Customer --> UC_Wishlist
Customer --> UC_Review

UC_Personal ..> UC_Behavior : <<include>>

UC_Personal <-- AISys
UC_Similar <-- AISys
UC_Behavior <-- AISys

@enduml""",

    # 5. Phân hệ Quản trị hệ thống
    "usecase-admin": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Admin
actor :Admin: as Admin

' Ở GIỮA: System Boundary
rectangle "Phân hệ Cổng Quản trị Admin" {{
    usecase "Quản lý danh mục & thương hiệu" as UC_CatBrand
    usecase "Quản lý sản phẩm" as UC_Prod
    usecase "Cấu hình biến thể SKU & Kho" as UC_Variant
    usecase "Đồng bộ tìm kiếm Outbox" as UC_Outbox
    usecase "Xử lý đơn hàng" as UC_Order
    usecase "Xem thống kê doanh thu" as UC_Report
}}

' BÊN PHẢI: Secondary System Actor
actor :<<Elasticsearch>>: as ES

Admin --> UC_CatBrand
Admin --> UC_Prod
Admin --> UC_Order
Admin --> UC_Report

UC_Prod ..> UC_Variant : <<include>>
UC_Prod ..> UC_Outbox : <<include>>

UC_Outbox <-- ES

@enduml""",

    # 6. Sơ đồ tổng quan cấp Package
    "usecase-overview": f"""@startuml
{CLASSIC_SKINPARAM}
left to right direction

' BÊN TRÁI: Primary Actors
actor :Customer: as Customer
actor :Admin: as Admin

' Ở GIỮA: System Boundary
rectangle "Hệ thống Thương Mại Điện Tử Công Nghệ TechStore" {{
    usecase "Phân hệ Xác thực & Tài khoản" as P1
    usecase "Phân hệ Catalog & Tìm kiếm" as P2
    usecase "Phân hệ Giỏ hàng & Thanh toán" as P3
    usecase "Phân hệ Gợi ý thông minh AI" as P4
    usecase "Phân hệ Cổng Quản trị Admin" as P5
}}

' BÊN PHẢI: External Systems
actor :<<External Services>>: as ExtSys

Customer --> P1
Customer --> P2
Customer --> P3
Customer --> P4

Admin --> P1
Admin --> P5

P2 <-- ExtSys
P3 <-- ExtSys
P4 <-- ExtSys
P5 <-- ExtSys

@enduml"""
}

def encode_kroki(puml_text):
    zlibbed = zlib.compress(puml_text.encode("utf-8"))[2:-4]
    b64 = base64.b64encode(zlibbed).decode("utf-8")
    trans = str.maketrans("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/",
                          "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_")
    return b64.translate(trans)

for name, content in diagrams.items():
    puml_file = os.path.join(diagrams_dir, f"{name}.puml")
    svg_file = os.path.join(diagrams_dir, f"{name}.svg")
    
    with open(puml_file, "w", encoding="utf-8") as f:
        f.write(content)
    
    encoded = encode_kroki(content)
    url = f"https://kroki.io/plantuml/svg/{encoded}"
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            svg_data = resp.read()
            with open(svg_file, "wb") as out:
                out.write(svg_data)
            print(f"Generated {name}.svg ({len(svg_data)} bytes)")
    except Exception as e:
        print(f"Error {name}: {e}")
    time.sleep(0.4)

print("Generated all classic diagrams with STRICT Left-Right Actor layout!")

