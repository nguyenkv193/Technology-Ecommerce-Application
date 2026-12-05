import zlib
import base64
import urllib.request
import re

puml = """@startuml
!theme plain
skinparam backgroundColor #FFFFFF
skinparam shadowing false
skinparam defaultFontName Arial
skinparam defaultFontSize 13
skinparam actorStyle default

skinparam actor {
    BackgroundColor #FFFFFF
    BorderColor #000000
    FontColor #000000
    BorderThickness 1.2
}
skinparam usecase {
    BackgroundColor #FFFFFF
    BorderColor #000000
    FontColor #000000
    BorderThickness 1.2
}
skinparam rectangle {
    BackgroundColor #FFFFFF
    BorderColor #000000
    BorderThickness 1.2
    FontColor #000000
    roundcorner 0
}
skinparam arrow {
    Color #000000
    FontColor #000000
}

left to right direction

' LEFT ACTOR
actor :Customer: as Customer

' SYSTEM BOUNDARY (MIDDLE)
rectangle "Phân hệ Giỏ hàng, Đặt hàng & Thanh toán" {
    usecase "Xem giỏ hàng" as UC_Cart
    usecase "Theo dõi trạng thái đơn" as UC_Track
    usecase "Đặt hàng" as UC_Order
    usecase "Chọn địa chỉ giao hàng" as UC_Addr
    usecase "Kiểm tra tồn kho" as UC_Stock
    usecase "Thanh toán" as UC_Pay
    usecase "Áp dụng mã giảm giá" as UC_Coupon
}

' RIGHT ACTOR (Declared AFTER rectangle)
actor :<<Payment Gateway>>: as VNPay

' Connections
Customer --> UC_Cart
Customer --> UC_Track
Customer --> UC_Order

UC_Order ..> UC_Stock : <<include>>
UC_Order ..> UC_Addr : <<include>>
UC_Order ..> UC_Pay : <<include>>
UC_Coupon ..> UC_Order : <<extend>>

UC_Pay <-- VNPay

@enduml"""

zlibbed = zlib.compress(puml.encode('utf-8'))[2:-4]
b64 = base64.b64encode(zlibbed).decode('utf-8')
trans = str.maketrans('ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/',
                      '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_')
encoded = b64.translate(trans)

req = urllib.request.Request(f'https://kroki.io/plantuml/svg/{encoded}', headers={'User-Agent': 'Mozilla/5.0'})
with urllib.request.urlopen(req) as resp:
    svg_data = resp.read().decode('utf-8')

# Check coordinates of Customer and VNPay in the SVG
# Look for text or ellipse coordinates for Customer and VNPay
print("SVG length:", len(svg_data))
match_cust = re.search(r'data-qualified-name="Customer".*?<ellipse cx="([\d\.]+)" cy="([\d\.]+)"', svg_data)
match_vnpay = re.search(r'data-qualified-name="VNPay".*?<ellipse cx="([\d\.]+)" cy="([\d\.]+)"', svg_data)
match_rect = re.search(r'<rect x="([\d\.]+)" y="([\d\.]+)" width="([\d\.]+)" height="([\d\.]+)"', svg_data)

if match_cust and match_vnpay and match_rect:
    cx = float(match_cust.group(1))
    vx = float(match_vnpay.group(1))
    rx = float(match_rect.group(1))
    rw = float(match_rect.group(3))
    print(f"Customer X: {cx}")
    print(f"Rectangle: X={rx} to X={rx+rw}")
    print(f"VNPay X: {vx}")
    if cx < rx and vx > (rx + rw):
        print("SUCCESS! Customer is on the LEFT, Rectangle in the MIDDLE, VNPay is on the RIGHT!")
    else:
        print("Not positioned left-right properly!")

