import os
import xml.etree.ElementTree as ET

def escape_xml(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

def gen_single_canvas_usecase():
    lines = [
        '<mxfile host="Electron" modified="2026-11-04T13:40:00.000Z" agent="Antigravity" version="21.0.0" type="device">',
        '  <diagram id="techstore-usecases-all" name="Sơ đồ Use Case Toàn hệ thống TechStore">',
        '    <mxGraphModel dx="1600" dy="1100" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="1700" pageHeight="1450" math="0" shadow="0">',
        '      <root>',
        '        <mxCell id="0" />',
        '        <mxCell id="1" parent="0" />',
        
        # Outer System Boundary
        '        <!-- Khung bao quát toàn bộ hệ thống -->',
        '        <mxCell id="sys_boundary" value="HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ TECHSTORE (CHUYÊN ĐỒ CÔNG NGHỆ &amp; TÍCH HỢP AI)" style="shape=rect;rounded=1;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=15;fontFamily=Helvetica;strokeColor=#475569;strokeWidth=2;fillColor=#F8FAFC;spacingTop=16;dashPattern=8 4;strokeOpacity=80;" vertex="1" parent="1">',
        '          <mxGeometry x="190" y="40" width="1280" height="1340" as="geometry" />',
        '        </mxCell>',
    ]
    
    # ACTORS
    actors = [
        # Left Side Actors
        {"id": "act_google", "label": "«Dịch vụ xác thực»\nGoogle Identity", "x": 50, "y": 140, "ext": True},
        {"id": "act_guest", "label": "Khách vãng lai\n(Guest)", "x": 50, "y": 320, "ext": False},
        {"id": "act_customer", "label": "Khách hàng\n(Customer)", "x": 50, "y": 680, "ext": False},
        {"id": "act_vnpay", "label": "«Cổng thanh toán»\nVNPay Gateway", "x": 50, "y": 1150, "ext": True},
        
        # Right Side Actors
        {"id": "act_ai", "label": "«Dịch vụ Trí tuệ AI»\nAI Recommender", "x": 1530, "y": 250, "ext": True},
        {"id": "act_es", "label": "«Máy chủ tìm kiếm»\nElasticsearch", "x": 1530, "y": 620, "ext": True},
        {"id": "act_admin", "label": "Quản trị viên\n(Admin)", "x": 1530, "y": 930, "ext": False},
    ]
    
    lines.append('        <!-- Các tác nhân (Actors) -->')
    for a in actors:
        aid = a["id"]
        lbl = escape_xml(a["label"]).replace("\n", "&lt;br&gt;")
        x, y = a["x"], a["y"]
        if a["ext"]:
            style = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#475569;fillColor=#F1F5F9;strokeWidth=1.5;fontFamily=Helvetica;fontSize=11;"
        else:
            style = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#0F172A;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Helvetica;fontSize=12;fontStyle=1;"
        lines.append(f'        <mxCell id="{aid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{x}" y="{y}" width="45" height="75" as="geometry" />')
        lines.append('        </mxCell>')
        
    # MODULES (SWIMLANES / BOUNDARIES)
    modules = [
        # Col 1: Modules 1, 2, 3
        {
            "id": "mod_1",
            "title": "Phân hệ 1: Tài khoản &amp; Xác thực người dùng",
            "x": 220, "y": 80, "w": 590, "h": 360,
            "header_color": "#2563EB", "fill_color": "#EFF6FF", "border_color": "#3B82F6",
            "usecases": [
                {"id": "uc_reg", "lbl": "Đăng ký tài khoản mới", "x": 250, "y": 130, "w": 185, "h": 46, "type": "main"},
                {"id": "uc_login", "lbl": "Đăng nhập hệ thống", "x": 250, "y": 200, "w": 185, "h": 46, "type": "main"},
                {"id": "uc_profile", "lbl": "Chỉnh sửa thông tin cá nhân", "x": 250, "y": 275, "w": 185, "h": 46, "type": "main"},
                {"id": "uc_pass", "lbl": "Đổi mật khẩu bảo vệ", "x": 250, "y": 350, "w": 185, "h": 46, "type": "main"},
                
                {"id": "uc_google", "lbl": "Đăng nhập nhanh bằng Google", "x": 480, "y": 160, "w": 195, "h": 46, "type": "sub"},
                {"id": "uc_refresh", "lbl": "Tự động gia hạn phiên", "x": 480, "y": 235, "w": 195, "h": 46, "type": "sub"},
                {"id": "uc_addr", "lbl": "Lưu &amp; quản lý địa chỉ nhận hàng", "x": 480, "y": 310, "w": 205, "h": 46, "type": "sub"},
            ]
        },
        {
            "id": "mod_2",
            "title": "Phân hệ 2: Khám phá &amp; Tìm kiếm sản phẩm",
            "x": 220, "y": 470, "w": 590, "h": 370,
            "header_color": "#0284C7", "fill_color": "#E0F2FE", "border_color": "#0284C7",
            "usecases": [
                {"id": "uc_cat", "lbl": "Duyệt sản phẩm theo danh mục", "x": 250, "y": 520, "w": 195, "h": 46, "type": "main"},
                {"id": "uc_search", "lbl": "Tìm kiếm sản phẩm nhanh", "x": 250, "y": 605, "w": 190, "h": 46, "type": "main"},
                {"id": "uc_detail", "lbl": "Xem thông tin chi tiết sản phẩm", "x": 250, "y": 700, "w": 200, "h": 46, "type": "main"},
                
                {"id": "uc_filter", "lbl": "Lọc theo giá &amp; thương hiệu", "x": 485, "y": 550, "w": 195, "h": 46, "type": "sub"},
                {"id": "uc_sku", "lbl": "Chọn màu sắc &amp; cấu hình (SKU)", "x": 485, "y": 650, "w": 205, "h": 46, "type": "sub"},
                {"id": "uc_fallback", "lbl": "Tự động chuyển tìm kiếm dự phòng", "x": 485, "y": 750, "w": 205, "h": 46, "type": "sub"},
            ]
        },
        {
            "id": "mod_3",
            "title": "Phân hệ 3: Giỏ hàng, Đặt hàng &amp; Thanh toán",
            "x": 220, "y": 870, "w": 590, "h": 470,
            "header_color": "#16A34A", "fill_color": "#DCFCE7", "border_color": "#16A34A",
            "usecases": [
                {"id": "uc_cart", "lbl": "Xem &amp; quản lý giỏ hàng", "x": 250, "y": 920, "w": 185, "h": 46, "type": "main"},
                {"id": "uc_order", "lbl": "Đặt mua hàng", "x": 250, "y": 1000, "w": 180, "h": 46, "type": "main"},
                {"id": "uc_track", "lbl": "Tra cứu tiến độ đơn hàng", "x": 250, "y": 1110, "w": 185, "h": 46, "type": "main"},
                {"id": "uc_coupon", "lbl": "Nhập mã giảm giá / Voucher", "x": 250, "y": 1210, "w": 190, "h": 46, "type": "sub"},
                
                {"id": "uc_stock", "lbl": "Kiểm tra tồn kho tức thì", "x": 485, "y": 960, "w": 190, "h": 46, "type": "sub"},
                {"id": "uc_addr_pick", "lbl": "Chọn địa chỉ giao hàng", "x": 485, "y": 1040, "w": 190, "h": 46, "type": "sub"},
                {"id": "uc_pay", "lbl": "Thanh toán (VNPay hoặc COD)", "x": 485, "y": 1130, "w": 200, "h": 46, "type": "sub"},
            ]
        },
        # Col 2: Modules 4, 5
        {
            "id": "mod_4",
            "title": "Phân hệ 4: Gợi ý thông minh AI &amp; Đánh giá",
            "x": 845, "y": 80, "w": 590, "h": 450,
            "header_color": "#7C3AED", "fill_color": "#EDE9FE", "border_color": "#8B5CF6",
            "usecases": [
                {"id": "uc_best", "lbl": "Khám phá sản phẩm hot / bán chạy", "x": 875, "y": 130, "w": 205, "h": 46, "type": "main"},
                {"id": "uc_similar", "lbl": "Xem các sản phẩm tương tự", "x": 875, "y": 205, "w": 195, "h": 46, "type": "main"},
                {"id": "uc_personal", "lbl": "Nhận gợi ý riêng theo sở thích", "x": 875, "y": 280, "w": 205, "h": 46, "type": "main"},
                {"id": "uc_wishlist", "lbl": "Lưu vào danh sách yêu thích", "x": 875, "y": 365, "w": 195, "h": 46, "type": "main"},
                {"id": "uc_review", "lbl": "Đánh giá &amp; gửi nhận xét sản phẩm", "x": 875, "y": 450, "w": 210, "h": 46, "type": "main"},
                
                {"id": "uc_behavior", "lbl": "Ghi nhận lịch sử xem &amp; tương tác", "x": 1120, "y": 280, "w": 220, "h": 46, "type": "sub"},
            ]
        },
        {
            "id": "mod_5",
            "title": "Phân hệ 5: Cổng Quản trị Cửa hàng (Admin Portal)",
            "x": 845, "y": 560, "w": 590, "h": 780,
            "header_color": "#EA580C", "fill_color": "#FFEDD5", "border_color": "#F97316",
            "usecases": [
                {"id": "uc_catbrand", "lbl": "Quản lý thương hiệu &amp; danh mục", "x": 875, "y": 620, "w": 205, "h": 46, "type": "main"},
                {"id": "uc_prod", "lbl": "Đăng &amp; quản lý danh sách sản phẩm", "x": 875, "y": 720, "w": 215, "h": 46, "type": "main"},
                {"id": "uc_orders", "lbl": "Duyệt &amp; cập nhật tiến độ đơn hàng", "x": 875, "y": 840, "w": 215, "h": 46, "type": "main"},
                {"id": "uc_users", "lbl": "Quản lý tài khoản khách hàng", "x": 875, "y": 950, "w": 200, "h": 46, "type": "main"},
                {"id": "uc_stats", "lbl": "Xem báo cáo doanh số &amp; thống kê", "x": 875, "y": 1060, "w": 215, "h": 46, "type": "main"},
                
                {"id": "uc_sku_mgmt", "lbl": "Cấu hình phân loại &amp; tồn kho (SKU)", "x": 1120, "y": 680, "w": 215, "h": 46, "type": "sub"},
                {"id": "uc_outbox", "lbl": "Tự động đồng bộ tìm kiếm", "x": 1120, "y": 765, "w": 200, "h": 46, "type": "sub"},
            ]
        }
    ]
    
    for m in modules:
        mid = m["id"]
        title = m["title"]
        x, y, w, h = m["x"], m["y"], m["w"], m["h"]
        hdr = m["header_color"]
        fill = m["fill_color"]
        border = m["border_color"]
        
        # Module Container Box
        style_mod = f"shape=rect;rounded=1;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=13;fontFamily=Helvetica;strokeColor={border};strokeWidth=1.8;fillColor={fill};spacingTop=10;fontColor={hdr};"
        lines.append(f'        <!-- Vùng module: {title} -->')
        lines.append(f'        <mxCell id="{mid}" value="{title}" style="{style_mod}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
        lines.append('        </mxCell>')
        
        # Inner Use Cases
        for uc in m["usecases"]:
            uid = uc["id"]
            ulbl = uc["lbl"]
            ux, uy, uw, uh = uc["x"], uc["y"], uc["w"], uc["h"]
            if uc["type"] == "main":
                ustyle = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#0F172A;fillColor=#FFFFFF;strokeWidth=1.3;fontColor=#0F172A;"
            else:
                ustyle = f"ellipse;whiteSpace=wrap;html=1;fontSize=11.5;fontFamily=Helvetica;strokeColor={border};fillColor=#FFFFFF;strokeWidth=1.2;fontColor=#1E293B;"
            lines.append(f'        <mxCell id="{uid}" value="{ulbl}" style="{ustyle}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ux}" y="{uy}" width="{uw}" height="{uh}" as="geometry" />')
            lines.append('        </mxCell>')

    # EDGES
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
        
        # Internal Module 1 Relationships
        {"src": "uc_google", "tgt": "uc_login", "type": "extend"},
        {"src": "uc_login", "tgt": "uc_refresh", "type": "include"},
        
        # Internal Module 2 Relationships
        {"src": "uc_filter", "tgt": "uc_cat", "type": "extend"},
        {"src": "uc_filter", "tgt": "uc_search", "type": "extend"},
        {"src": "uc_detail", "tgt": "uc_sku", "type": "include"},
        {"src": "uc_fallback", "tgt": "uc_search", "type": "extend"},
        
        # Internal Module 3 Relationships
        {"src": "uc_order", "tgt": "uc_stock", "type": "include"},
        {"src": "uc_order", "tgt": "uc_addr_pick", "type": "include"},
        {"src": "uc_order", "tgt": "uc_pay", "type": "include"},
        {"src": "uc_coupon", "tgt": "uc_order", "type": "extend"},
        
        # Internal Module 4 Relationships
        {"src": "uc_personal", "tgt": "uc_behavior", "type": "include"},
        
        # Internal Module 5 Relationships
        {"src": "uc_prod", "tgt": "uc_sku_mgmt", "type": "include"},
        {"src": "uc_prod", "tgt": "uc_outbox", "type": "include"},
    ]
    
    lines.append('        <!-- Các mối quan hệ (Edges: Association, Include, Extend) -->')
    for i, e in enumerate(edges, 1):
        src = e["src"]
        tgt = e["tgt"]
        etype = e["type"]
        if etype == "solid":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#334155;strokeWidth=1.2;endArrow=classic;endFill=1;"
            lines.append(f'        <mxCell id="e_{i}" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')
        elif etype == "include":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#64748B;dashed=1;endArrow=open;fontSize=11;fontColor=#475569;"
            lines.append(f'        <mxCell id="e_{i}" value="&amp;laquo;include&amp;raquo;" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')
        elif etype == "extend":
            style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#64748B;dashed=1;endArrow=open;fontSize=11;fontColor=#475569;"
            lines.append(f'        <mxCell id="e_{i}" value="&amp;laquo;extend&amp;raquo;" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')
            
    lines.append('      </root>')
    lines.append('    </mxGraphModel>')
    lines.append('  </diagram>')
    lines.append('</mxfile>')
    
    return '\n'.join(lines)

xml_content = gen_single_canvas_usecase()
out_file = r"d:\Technology-Ecommerce-Application\docs\diagrams\TechStore_UseCases.drawio"
with open(out_file, "w", encoding="utf-8") as f:
    f.write(xml_content)

print(f"Generated single-canvas draw.io file with length {len(xml_content)} chars at {out_file}")

