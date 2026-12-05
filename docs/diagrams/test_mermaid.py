import zlib
import base64
import urllib.request

mermaid_code = """flowchart LR
    Customer["Customer"]

    subgraph SystemBoundary ["Phân hệ Giỏ hàng, Đặt hàng & Thanh toán"]
        direction TB
        UC_Cart(["Xem giỏ hàng"])
        UC_Track(["Theo dõi đơn hàng"])
        UC_Order(["Đặt hàng"])
        UC_Stock(["Kiểm tra tồn kho"])
        UC_Addr(["Chọn địa chỉ giao hàng"])
        UC_Pay(["Thanh toán"])
        UC_Coupon(["Áp dụng mã giảm giá"])
    end

    VNPay["&laquo;Payment Gateway&raquo;"]

    Customer --> UC_Cart
    Customer --> UC_Track
    Customer --> UC_Order

    UC_Order -.->|&laquo;include&raquo;| UC_Stock
    UC_Order -.->|&laquo;include&raquo;| UC_Addr
    UC_Order -.->|&laquo;include&raquo;| UC_Pay
    UC_Coupon -.->|&laquo;extend&raquo;| UC_Order

    UC_Pay <-- VNPay
"""

zlibbed = zlib.compress(mermaid_code.encode('utf-8'))[2:-4]
b64 = base64.b64encode(zlibbed).decode('utf-8')
trans = str.maketrans('ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/',
                      '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_')
encoded = b64.translate(trans)

req = urllib.request.Request(f'https://kroki.io/mermaid/svg/{encoded}', headers={'User-Agent': 'Mozilla/5.0'})
try:
    with urllib.request.urlopen(req) as resp:
        svg = resp.read().decode('utf-8')
        print("Mermaid SVG length:", len(svg))
        # check positions of Customer, SystemBoundary, VNPay
        import re
        c_pos = re.search(r'id="[^"]*Customer[^"]*".*?transform="translate\(([\d\.]+)', svg)
        v_pos = re.search(r'id="[^"]*VNPay[^"]*".*?transform="translate\(([\d\.]+)', svg)
        if c_pos and v_pos:
            print(f"Customer X: {c_pos.group(1)}, VNPay X: {v_pos.group(1)}")
except Exception as e:
    print("Error:", e)

