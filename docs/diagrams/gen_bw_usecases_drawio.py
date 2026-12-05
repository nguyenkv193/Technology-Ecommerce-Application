import os
import xml.etree.ElementTree as ET

def escape_xml(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

def gen_black_white_usecases():
    lines = [
        '<mxfile host="Electron" modified="2026-11-04T13:48:00.000Z" agent="Antigravity" version="21.0.0" type="device">',
        '  <diagram id="techstore-bw-usecases" name="Sơ đồ Use Case Hệ thống TechStore">',
        '    <mxGraphModel dx="1600" dy="1100" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="1650" pageHeight="1450" math="0" shadow="0">',
        '      <root>',
        '        <mxCell id="0" />',
        '        <mxCell id="1" parent="0" />',
    ]

    # ACTORS (Pure Black & White)
    actors = [
        # Left Side
        {"id": "act_google", "label": "«Google Identity»", "x": 50, "y": 80, "w": 40, "h": 70},
        {"id": "act_guest", "label": "Khách vãng lai\n(Guest)", "x": 50, "y": 250, "w": 40, "h": 70},
        {"id": "act_customer", "label": "Khách hàng\n(Customer)", "x": 50, "y": 620, "w": 40, "h": 70},
        {"id": "act_vnpay", "label": "«Cổng thanh toán»\nVNPay Gateway", "x": 50, "y": 1130, "w": 40, "h": 70},
        
        # Right Side
        {"id": "act_ai", "label": "«Dịch vụ AI»\nAI Recommender", "x": 1500, "y": 210, "w": 40, "h": 70},
        {"id": "act_es", "label": "«Máy chủ tìm kiếm»\nElasticsearch", "x": 1500, "y": 570, "w": 40, "h": 70},
        {"id": "act_admin", "label": "Quản trị viên\n(Admin)", "x": 1500, "y": 880, "w": 40, "h": 70},
    ]

    lines.append('        <!-- CÁC TÁC NHÂN (ACTORS - TRẮNG ĐEN) -->')
    for a in actors:
        aid = a["id"]
        lbl = escape_xml(a["label"]).replace("\n", "&lt;br&gt;")
        x, y, w, h = a["x"], a["y"], a["w"], a["h"]
        style = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Helvetica;fontSize=12;fontStyle=1;fontColor=#000000;"
        lines.append(f'        <mxCell id="{aid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
        lines.append('        </mxCell>')

    # MODULES (SEPARATE BOXES, NO COMMON OUTER CONTAINER, PURE B&W)
    modules = [
        # Module 1
        {
            "id": "mod_1",
            "title": "Phân hệ 1: Xác thực &amp; Tài khoản người dùng",
            "x": 200, "y": 40, "w": 580, "h": 360,
            "usecases": [
                {"id": "uc_reg", "lbl": "Đăng ký tài khoản mới", "x": 230, "y": 90, "w": 180, "h": 46},
                {"id": "uc_login", "lbl": "Đăng nhập hệ thống", "x": 230, "y": 160, "w": 180, "h": 46},
                {"id": "uc_profile", "lbl": "Chỉnh sửa thông tin cá nhân", "x": 230, "y": 240, "w": 185, "h": 46},
                {"id": "uc_pass", "lbl": "Đổi mật khẩu bảo vệ", "x": 230, "y": 320, "w": 180, "h": 46},
                {"id": "uc_google", "lbl": "Đăng nhập nhanh bằng Google", "x": 470, "y": 125, "w": 190, "h": 46},
                {"id": "uc_refresh", "lbl": "Tự động gia hạn phiên đăng nhập", "x": 470, "y": 205, "w": 195, "h": 46},
                {"id": "uc_addr", "lbl": "Lưu &amp; quản lý địa chỉ nhận hàng", "x": 470, "y": 285, "w": 195, "h": 46},
            ]
        },
        # Module 2
        {
            "id": "mod_2",
            "title": "Phân hệ 2: Khám phá &amp; Tìm kiếm sản phẩm",
            "x": 200, "y": 430, "w": 580, "h": 380,
            "usecases": [
                {"id": "uc_cat", "lbl": "Duyệt sản phẩm theo danh mục", "x": 230, "y": 480, "w": 190, "h": 46},
                {"id": "uc_search", "lbl": "Tìm kiếm sản phẩm nhanh", "x": 230, "y": 570, "w": 185, "h": 46},
                {"id": "uc_detail", "lbl": "Xem thông tin chi tiết sản phẩm", "x": 230, "y": 660, "w": 195, "h": 46},
                {"id": "uc_filter", "lbl": "Lọc theo giá &amp; thương hiệu", "x": 470, "y": 515, "w": 190, "h": 46},
                {"id": "uc_sku", "lbl": "Chọn màu sắc &amp; cấu hình (SKU)", "x": 470, "y": 620, "w": 195, "h": 46},
                {"id": "uc_fallback", "lbl": "Tự động chuyển tìm kiếm dự phòng", "x": 470, "y": 720, "w": 195, "h": 46},
            ]
        },
        # Module 3
        {
            "id": "mod_3",
            "title": "Phân hệ 3: Giỏ hàng, Đặt hàng &amp; Thanh toán",
            "x": 200, "y": 840, "w": 580, "h": 480,
            "usecases": [
                {"id": "uc_cart", "lbl": "Xem &amp; quản lý giỏ hàng", "x": 230, "y": 890, "w": 180, "h": 46},
                {"id": "uc_order", "lbl": "Đặt mua hàng", "x": 230, "y": 980, "w": 175, "h": 46},
                {"id": "uc_track", "lbl": "Tra cứu tiến độ đơn hàng", "x": 230, "y": 1090, "w": 180, "h": 46},
                {"id": "uc_coupon", "lbl": "Nhập mã giảm giá / Voucher", "x": 230, "y": 1200, "w": 185, "h": 46},
                {"id": "uc_stock", "lbl": "Kiểm tra số lượng còn trong kho", "x": 470, "y": 940, "w": 195, "h": 46},
                {"id": "uc_addr_pick", "lbl": "Chọn địa chỉ nhận hàng", "x": 470, "y": 1020, "w": 185, "h": 46},
                {"id": "uc_pay", "lbl": "Thanh toán (VNPay hoặc COD)", "x": 470, "y": 1110, "w": 195, "h": 46},
            ]
        },
        # Module 4
        {
            "id": "mod_4",
            "title": "Phân hệ 4: Gợi ý thông minh AI &amp; Đánh giá",
            "x": 840, "y": 40, "w": 580, "h": 460,
            "usecases": [
                {"id": "uc_best", "lbl": "Khám phá sản phẩm hot / bán chạy", "x": 870, "y": 90, "w": 195, "h": 46},
                {"id": "uc_similar", "lbl": "Xem các sản phẩm tương tự", "x": 870, "y": 170, "w": 185, "h": 46},
                {"id": "uc_personal", "lbl": "Nhận gợi ý riêng theo sở thích", "x": 870, "y": 250, "w": 195, "h": 46},
                {"id": "uc_wishlist", "lbl": "Lưu vào danh sách yêu thích", "x": 870, "y": 340, "w": 190, "h": 46},
                {"id": "uc_review", "lbl": "Đánh giá &amp; gửi nhận xét sản phẩm", "x": 870, "y": 420, "w": 200, "h": 46},
                {"id": "uc_behavior", "lbl": "Ghi nhận lịch sử xem &amp; tương tác", "x": 1110, "y": 250, "w": 200, "h": 46},
            ]
        },
        # Module 5
        {
            "id": "mod_5",
            "title": "Phân hệ 5: Cổng Quản trị Cửa hàng (Admin Portal)",
            "x": 840, "y": 530, "w": 580, "h": 790,
            "usecases": [
                {"id": "uc_catbrand", "lbl": "Quản lý thương hiệu &amp; danh mục", "x": 870, "y": 590, "w": 200, "h": 46},
                {"id": "uc_prod", "lbl": "Đăng &amp; quản lý danh sách sản phẩm", "x": 870, "y": 700, "w": 210, "h": 46},
                {"id": "uc_orders", "lbl": "Duyệt &amp; cập nhật tiến độ đơn hàng", "x": 870, "y": 830, "w": 210, "h": 46},
                {"id": "uc_users", "lbl": "Quản lý tài khoản khách hàng", "x": 870, "y": 940, "w": 195, "h": 46},
                {"id": "uc_stats", "lbl": "Xem báo cáo doanh số &amp; thống kê", "x": 870, "y": 1050, "w": 210, "h": 46},
                {"id": "uc_sku_mgmt", "lbl": "Cấu hình phân loại &amp; tồn kho (SKU)", "x": 1115, "y": 660, "w": 200, "h": 46},
                {"id": "uc_outbox", "lbl": "Tự động đồng bộ tìm kiếm", "x": 1115, "y": 745, "w": 190, "h": 46},
            ]
        }
    ]

    for m in modules:
        mid = m["id"]
        title = m["title"]
        x, y, w, h = m["x"], m["y"], m["w"], m["h"]
        
        # Module Rectangle (White background, Black border, crisp line)
        style_mod = "shape=rect;rounded=0;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=13;fontFamily=Helvetica;strokeColor=#000000;strokeWidth=1.5;fillColor=#FFFFFF;spacingTop=8;fontColor=#000000;"
        lines.append(f'        <!-- KHUNG PHÂN HỆ: {title} -->')
        lines.append(f'        <mxCell id="{mid}" value="{title}" style="{style_mod}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
        lines.append('        </mxCell>')
        
        # Use cases inside (White ellipse, Black border)
        for uc in m["usecases"]:
            uid = uc["id"]
            ulbl = uc["lbl"]
            ux, uy, uw, uh = uc["x"], uc["y"], uc["w"], uc["h"]
            ustyle = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.2;fontColor=#000000;"
            lines.append(f'        <mxCell id="{uid}" value="{ulbl}" style="{ustyle}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ux}" y="{uy}" width="{uw}" height="{uh}" as="geometry" />')
            lines.append('        </mxCell>')

    # EDGES (Black & White)
    edges = [
        # Actor Guest connections
        {"src": "act_guest", "tgt": "uc_reg", "type": "solid"},
        {"src": "act_guest", "tgt": "uc_login", "type": "solid"},
        {"src": "act_guest", "tgt": "uc_cat", "type": "solid"},
        {"src": "act_guest", "tgt": "uc_search", "type": "solid"},
        {"src": "act_guest", "tgt": "uc_best", "type": "solid"},
        
        # Actor Customer connections
        {"src": "act_customer", "tgt": "uc_profile", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_pass", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_addr", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_detail", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_cart", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_order", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_track", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_similar", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_personal", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_wishlist", "type": "solid"},
        {"src": "act_customer", "tgt": "uc_review", "type": "solid"},
        
        # Actor Admin connections
        {"src": "act_admin", "tgt": "uc_catbrand", "type": "solid"},
        {"src": "act_admin", "tgt": "uc_prod", "type": "solid"},
        {"src": "act_admin", "tgt": "uc_orders", "type": "solid"},
        {"src": "act_admin", "tgt": "uc_users", "type": "solid"},
        {"src": "act_admin", "tgt": "uc_stats", "type": "solid"},
        
        # External Systems connections
        {"src": "act_google", "tgt": "uc_google", "type": "solid"},
        {"src": "act_vnpay", "tgt": "uc_pay", "type": "solid"},
        {"src": "act_ai", "tgt": "uc_similar", "type": "solid"},
        {"src": "act_ai", "tgt": "uc_personal", "type": "solid"},
        {"src": "act_ai", "tgt": "uc_behavior", "type": "solid"},
        {"src": "act_es", "tgt": "uc_search", "type": "solid"},
        {"src": "act_es", "tgt": "uc_outbox", "type": "solid"},
        
        # Module 1 Relations
        {"src": "uc_google", "tgt": "uc_login", "type": "extend"},
        {"src": "uc_login", "tgt": "uc_refresh", "type": "include"},
        
        # Module 2 Relations
        {"src": "uc_filter", "tgt": "uc_cat", "type": "extend"},
        {"src": "uc_filter", "tgt": "uc_search", "type": "extend"},
        {"src": "uc_detail", "tgt": "uc_sku", "type": "include"},
        {"src": "uc_fallback", "tgt": "uc_search", "type": "extend"},
        
        # Module 3 Relations
        {"src": "uc_order", "tgt": "uc_stock", "type": "include"},
        {"src": "uc_order", "tgt": "uc_addr_pick", "type": "include"},
        {"src": "uc_order", "tgt": "uc_pay", "type": "include"},
        {"src": "uc_coupon", "tgt": "uc_order", "type": "extend"},
        
        # Module 4 Relations
        {"src": "uc_personal", "tgt": "uc_behavior", "type": "include"},
        
        # Module 5 Relations
        {"src": "uc_prod", "tgt": "uc_sku_mgmt", "type": "include"},
        {"src": "uc_prod", "tgt": "uc_outbox", "type": "include"},
    ]

    lines.append('        <!-- CÁC MỐI QUAN HỆ (EDGES - TRẮNG ĐEN) -->')
    for i, e in enumerate(edges, 1):
        src = e["src"]
        tgt = e["tgt"]
        etype = e["type"]
        if etype == "solid":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#000000;strokeWidth=1.2;endArrow=classic;endFill=1;"
            lines.append(f'        <mxCell id="e_{i}" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')
        elif etype == "include":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#000000;strokeWidth=1.1;dashed=1;endArrow=open;fontSize=11;fontColor=#000000;"
            lines.append(f'        <mxCell id="e_{i}" value="&amp;laquo;include&amp;raquo;" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')
        elif etype == "extend":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#000000;strokeWidth=1.1;dashed=1;endArrow=open;fontSize=11;fontColor=#000000;"
            lines.append(f'        <mxCell id="e_{i}" value="&amp;laquo;extend&amp;raquo;" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')

    lines.append('      </root>')
    lines.append('    </mxGraphModel>')
    lines.append('  </diagram>')
    lines.append('</mxfile>')

    return '\n'.join(lines)

xml_content = gen_black_white_usecases()
out_file = r"d:\Technology-Ecommerce-Application\docs\diagrams\TechStore_UseCases.drawio"
with open(out_file, "w", encoding="utf-8") as f:
    f.write(xml_content)

print(f"Generated clean B&W draw.io file with length {len(xml_content)} chars at {out_file}")

