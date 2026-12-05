import os
import xml.etree.ElementTree as ET

diagrams_data = [
    {
        "id": "overview",
        "name": "Tổng quan các Phân hệ",
        "boundary_title": "Hệ thống Thương mại Điện tử TechStore",
        "elements": [
            # Actors Left
            {"id": "act_guest", "type": "actor", "label": "Khách vãng lai\n(Guest)", "x": 60, "y": 140, "w": 40, "h": 70},
            {"id": "act_customer", "type": "actor", "label": "Khách hàng\n(Customer)", "x": 60, "y": 280, "w": 40, "h": 70},
            {"id": "act_admin", "type": "actor", "label": "Quản trị viên\n(Admin)", "x": 60, "y": 450, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Hệ thống Bán hàng Công nghệ TechStore", "x": 190, "y": 60, "w": 520, "h": 500},
            
            # Subsystems (Packages/High-level usecases)
            {"id": "p1", "type": "usecase_box", "label": "<b>Phân hệ 1:</b><br>Tài khoản & Xác thực", "x": 260, "y": 100, "w": 180, "h": 60},
            {"id": "p2", "type": "usecase_box", "label": "<b>Phân hệ 2:</b><br>Khám phá & Tìm kiếm", "x": 480, "y": 100, "w": 180, "h": 60},
            {"id": "p3", "type": "usecase_box", "label": "<b>Phân hệ 3:</b><br>Giỏ hàng & Thanh toán", "x": 260, "y": 260, "w": 180, "h": 60},
            {"id": "p4", "type": "usecase_box", "label": "<b>Phân hệ 4:</b><br>Gợi ý AI & Đánh giá", "x": 480, "y": 260, "w": 180, "h": 60},
            {"id": "p5", "type": "usecase_box", "label": "<b>Phân hệ 5:</b><br>Cổng Quản trị Admin", "x": 370, "y": 430, "w": 180, "h": 60},
            
            # Actors Right
            {"id": "act_es", "type": "actor_ext", "label": "«Dịch vụ»\nElasticsearch", "x": 770, "y": 100, "w": 40, "h": 70},
            {"id": "act_vnpay", "type": "actor_ext", "label": "«Cổng thanh toán»\nVNPay", "x": 770, "y": 250, "w": 40, "h": 70},
            {"id": "act_ai", "type": "actor_ext", "label": "«Dịch vụ AI»\nRecommender", "x": 770, "y": 360, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_guest", "target": "p1", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_guest", "target": "p2", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_customer", "target": "p1", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_customer", "target": "p2", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_customer", "target": "p3", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_customer", "target": "p4", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_admin", "target": "p1", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_admin", "target": "p5", "type": "solid", "exit": "right", "entry": "left"},
            {"source": "act_es", "target": "p2", "type": "solid", "exit": "left", "entry": "right"},
            {"source": "act_es", "target": "p5", "type": "solid", "exit": "left", "entry": "right"},
            {"source": "act_vnpay", "target": "p3", "type": "solid", "exit": "left", "entry": "right"},
            {"source": "act_ai", "target": "p4", "type": "solid", "exit": "left", "entry": "right"},
        ]
    },
    {
        "id": "module-1-auth",
        "name": "1. Tài khoản & Xác thực",
        "boundary_title": "Phân hệ Tài khoản & Hồ sơ người dùng",
        "elements": [
            # Actor Left
            {"id": "act_user", "type": "actor", "label": "Người dùng / Khách hàng", "x": 50, "y": 260, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Phân hệ Tài khoản & Xác thực", "x": 170, "y": 50, "w": 530, "h": 500},
            
            # Primary Use Cases
            {"id": "uc_reg", "type": "usecase", "label": "Đăng ký tài khoản mới", "x": 220, "y": 90, "w": 180, "h": 52},
            {"id": "uc_login", "type": "usecase", "label": "Đăng nhập hệ thống", "x": 220, "y": 180, "w": 180, "h": 52},
            {"id": "uc_profile", "type": "usecase", "label": "Chỉnh sửa thông tin cá nhân", "x": 220, "y": 270, "w": 190, "h": 52},
            {"id": "uc_pass", "type": "usecase", "label": "Đổi mật khẩu bảo vệ", "x": 220, "y": 360, "w": 180, "h": 52},
            {"id": "uc_addr", "type": "usecase", "label": "Lưu & quản lý địa chỉ nhận hàng", "x": 215, "y": 450, "w": 195, "h": 52},
            
            # Secondary / Included / Extended Use Cases
            {"id": "uc_google", "type": "usecase_sub", "label": "Đăng nhập nhanh bằng Google", "x": 480, "y": 130, "w": 190, "h": 52},
            {"id": "uc_refresh", "type": "usecase_sub", "label": "Tự động gia hạn phiên đăng nhập", "x": 480, "y": 220, "w": 190, "h": 52},
            
            # Actor Right
            {"id": "act_google", "type": "actor_ext", "label": "«Dịch vụ xác thực»\nGoogle Identity", "x": 760, "y": 130, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_user", "target": "uc_reg", "type": "solid"},
            {"source": "act_user", "target": "uc_login", "type": "solid"},
            {"source": "act_user", "target": "uc_profile", "type": "solid"},
            {"source": "act_user", "target": "uc_pass", "type": "solid"},
            {"source": "act_user", "target": "uc_addr", "type": "solid"},
            
            {"source": "uc_google", "target": "uc_login", "type": "extend"},
            {"source": "uc_login", "target": "uc_refresh", "type": "include"},
            {"source": "act_google", "target": "uc_google", "type": "solid"},
        ]
    },
    {
        "id": "module-2-catalog",
        "name": "2. Khám phá & Tìm kiếm",
        "boundary_title": "Phân hệ Khám phá & Tìm kiếm sản phẩm",
        "elements": [
            # Actor Left
            {"id": "act_cust", "type": "actor", "label": "Khách mua hàng\n(Customer)", "x": 50, "y": 250, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Phân hệ Khám phá & Tìm kiếm sản phẩm", "x": 170, "y": 50, "w": 540, "h": 490},
            
            # Primary Use Cases
            {"id": "uc_cat", "type": "usecase", "label": "Duyệt sản phẩm theo danh mục", "x": 220, "y": 90, "w": 190, "h": 52},
            {"id": "uc_search", "type": "usecase", "label": "Tìm kiếm sản phẩm nhanh", "x": 220, "y": 200, "w": 180, "h": 52},
            {"id": "uc_detail", "type": "usecase", "label": "Xem thông tin chi tiết sản phẩm", "x": 215, "y": 330, "w": 200, "h": 52},
            
            # Secondary / Included / Extended
            {"id": "uc_filter", "type": "usecase_sub", "label": "Lọc theo giá & thương hiệu", "x": 480, "y": 140, "w": 190, "h": 52},
            {"id": "uc_variant", "type": "usecase_sub", "label": "Chọn màu sắc & cấu hình (SKU)", "x": 480, "y": 330, "w": 200, "h": 52},
            {"id": "uc_fallback", "type": "usecase_sub", "label": "Tự động chuyển tìm kiếm dự phòng", "x": 480, "y": 430, "w": 205, "h": 52},
            
            # Actor Right
            {"id": "act_es", "type": "actor_ext", "label": "«Máy chủ tìm kiếm»\nElasticsearch", "x": 765, "y": 200, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_cust", "target": "uc_cat", "type": "solid"},
            {"source": "act_cust", "target": "uc_search", "type": "solid"},
            {"source": "act_cust", "target": "uc_detail", "type": "solid"},
            
            {"source": "uc_filter", "target": "uc_cat", "type": "extend"},
            {"source": "uc_filter", "target": "uc_search", "type": "extend"},
            {"source": "uc_detail", "target": "uc_variant", "type": "include"},
            {"source": "uc_fallback", "target": "uc_search", "type": "extend"},
            
            {"source": "act_es", "target": "uc_search", "type": "solid"},
        ]
    },
    {
        "id": "module-3-checkout",
        "name": "3. Giỏ hàng & Thanh toán",
        "boundary_title": "Phân hệ Giỏ hàng, Đặt hàng & Thanh toán",
        "elements": [
            # Actor Left
            {"id": "act_cust", "type": "actor", "label": "Khách mua hàng\n(Customer)", "x": 50, "y": 250, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Phân hệ Mua sắm, Đặt hàng & Thanh toán", "x": 170, "y": 40, "w": 550, "h": 530},
            
            # Primary Use Cases
            {"id": "uc_cart", "type": "usecase", "label": "Xem & quản lý giỏ hàng", "x": 220, "y": 80, "w": 180, "h": 52},
            {"id": "uc_track", "type": "usecase", "label": "Tra cứu tiến độ đơn hàng", "x": 220, "y": 160, "w": 180, "h": 52},
            {"id": "uc_order", "type": "usecase", "label": "Đặt mua hàng", "x": 220, "y": 270, "w": 170, "h": 52},
            {"id": "uc_coupon", "type": "usecase_sub", "label": "Áp dụng mã giảm giá / Voucher", "x": 215, "y": 420, "w": 195, "h": 52},
            
            # Sub Use Cases (Included in Order)
            {"id": "uc_stock", "type": "usecase_sub", "label": "Kiểm tra số lượng còn trong kho", "x": 480, "y": 200, "w": 200, "h": 52},
            {"id": "uc_addr_pick", "type": "usecase_sub", "label": "Chọn địa chỉ nhận hàng", "x": 480, "y": 280, "w": 185, "h": 52},
            {"id": "uc_pay", "type": "usecase_sub", "label": "Thanh toán (COD hoặc VNPay)", "x": 480, "y": 370, "w": 195, "h": 52},
            
            # Actor Right
            {"id": "act_vnpay", "type": "actor_ext", "label": "«Cổng thanh toán»\nVNPay Gateway", "x": 770, "y": 370, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_cust", "target": "uc_cart", "type": "solid"},
            {"source": "act_cust", "target": "uc_track", "type": "solid"},
            {"source": "act_cust", "target": "uc_order", "type": "solid"},
            
            {"source": "uc_order", "target": "uc_stock", "type": "include"},
            {"source": "uc_order", "target": "uc_addr_pick", "type": "include"},
            {"source": "uc_order", "target": "uc_pay", "type": "include"},
            {"source": "uc_coupon", "target": "uc_order", "type": "extend"},
            
            {"source": "act_vnpay", "target": "uc_pay", "type": "solid"},
        ]
    },
    {
        "id": "module-4-ai",
        "name": "4. Gợi ý AI & Đánh giá",
        "boundary_title": "Phân hệ Gợi ý AI & Tương tác khách hàng",
        "elements": [
            # Actor Left
            {"id": "act_cust", "type": "actor", "label": "Khách mua hàng\n(Customer)", "x": 50, "y": 260, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Phân hệ Gợi ý AI & Tương tác khách hàng", "x": 170, "y": 40, "w": 550, "h": 510},
            
            # Primary Use Cases
            {"id": "uc_best", "type": "usecase", "label": "Khám phá sản phẩm hot / bán chạy", "x": 220, "y": 70, "w": 195, "h": 52},
            {"id": "uc_similar", "type": "usecase", "label": "Xem các sản phẩm tương tự", "x": 220, "y": 150, "w": 185, "h": 52},
            {"id": "uc_personal", "type": "usecase", "label": "Nhận gợi ý riêng theo sở thích", "x": 220, "y": 240, "w": 195, "h": 52},
            {"id": "uc_wishlist", "type": "usecase", "label": "Lưu vào danh sách yêu thích", "x": 220, "y": 340, "w": 190, "h": 52},
            {"id": "uc_review", "type": "usecase", "label": "Đánh giá & gửi nhận xét sản phẩm", "x": 215, "y": 440, "w": 200, "h": 52},
            
            # Secondary / Included
            {"id": "uc_behavior", "type": "usecase_sub", "label": "Ghi nhận lịch sử xem & tương tác", "x": 485, "y": 240, "w": 205, "h": 52},
            
            # Actor Right
            {"id": "act_ai", "type": "actor_ext", "label": "«Dịch vụ Trí tuệ AI»\nAI Recommender", "x": 770, "y": 190, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_cust", "target": "uc_best", "type": "solid"},
            {"source": "act_cust", "target": "uc_similar", "type": "solid"},
            {"source": "act_cust", "target": "uc_personal", "type": "solid"},
            {"source": "act_cust", "target": "uc_wishlist", "type": "solid"},
            {"source": "act_cust", "target": "uc_review", "type": "solid"},
            
            {"source": "uc_personal", "target": "uc_behavior", "type": "include"},
            
            {"source": "act_ai", "target": "uc_similar", "type": "solid"},
            {"source": "act_ai", "target": "uc_personal", "type": "solid"},
            {"source": "act_ai", "target": "uc_behavior", "type": "solid"},
        ]
    },
    {
        "id": "module-5-admin",
        "name": "5. Quản trị hệ thống (Admin)",
        "boundary_title": "Phân hệ Cổng Quản trị Cửa hàng (Admin Portal)",
        "elements": [
            # Actor Left
            {"id": "act_admin", "type": "actor", "label": "Quản trị viên\n(Admin)", "x": 50, "y": 270, "w": 40, "h": 70},
            
            # Boundary
            {"id": "boundary", "type": "boundary", "label": "Phân hệ Cổng Quản trị Cửa hàng (Admin Portal)", "x": 170, "y": 40, "w": 550, "h": 520},
            
            # Primary Use Cases
            {"id": "uc_catbrand", "type": "usecase", "label": "Quản lý thương hiệu & danh mục", "x": 220, "y": 70, "w": 195, "h": 52},
            {"id": "uc_prod", "type": "usecase", "label": "Đăng & quản lý danh sách sản phẩm", "x": 215, "y": 170, "w": 205, "h": 52},
            {"id": "uc_orders", "type": "usecase", "label": "Duyệt & cập nhật tiến độ đơn hàng", "x": 215, "y": 280, "w": 205, "h": 52},
            {"id": "uc_users", "type": "usecase", "label": "Quản lý tài khoản khách hàng", "x": 220, "y": 370, "w": 190, "h": 52},
            {"id": "uc_stats", "type": "usecase", "label": "Xem báo cáo doanh số & thống kê", "x": 215, "y": 460, "w": 205, "h": 52},
            
            # Secondary / Included
            {"id": "uc_sku", "type": "usecase_sub", "label": "Quản lý phiên bản & số lượng kho", "x": 485, "y": 130, "w": 205, "h": 52},
            {"id": "uc_outbox", "type": "usecase_sub", "label": "Tự động đồng bộ tìm kiếm", "x": 485, "y": 210, "w": 195, "h": 52},
            
            # Actor Right
            {"id": "act_es", "type": "actor_ext", "label": "«Máy chủ tìm kiếm»\nElasticsearch", "x": 770, "y": 210, "w": 40, "h": 70},
        ],
        "edges": [
            {"source": "act_admin", "target": "uc_catbrand", "type": "solid"},
            {"source": "act_admin", "target": "uc_prod", "type": "solid"},
            {"source": "act_admin", "target": "uc_orders", "type": "solid"},
            {"source": "act_admin", "target": "uc_users", "type": "solid"},
            {"source": "act_admin", "target": "uc_stats", "type": "solid"},
            
            {"source": "uc_prod", "target": "uc_sku", "type": "include"},
            {"source": "uc_prod", "target": "uc_outbox", "type": "include"},
            
            {"source": "act_es", "target": "uc_outbox", "type": "solid"},
        ]
    }
]

def escape_xml(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

def build_drawio_xml():
    lines = ['<mxfile host="Electron" modified="2026-11-04T13:30:00.000Z" agent="Antigravity" version="21.0.0" type="device">']
    
    for diag in diagrams_data:
        d_id = diag["id"]
        d_name = escape_xml(diag["name"])
        lines.append(f'  <diagram id="{d_id}" name="{d_name}">')
        lines.append('    <mxGraphModel dx="1200" dy="800" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="900" pageHeight="650" math="0" shadow="0">')
        lines.append('      <root>')
        lines.append('        <mxCell id="0" />')
        lines.append('        <mxCell id="1" parent="0" />')
        
        # Elements
        for el in diag["elements"]:
            eid = el["id"]
            lbl = escape_xml(el["label"]).replace("\n", "&lt;br&gt;")
            x, y, w, h = el["x"], el["y"], el["w"], el["h"]
            
            if el["type"] == "boundary":
                style = "shape=rect;rounded=1;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=13;fontFamily=Helvetica;strokeColor=#475569;strokeWidth=1.5;fillColor=#F8FAFC;spacingTop=12;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
            elif el["type"] == "actor":
                style = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#0F172A;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Helvetica;fontSize=12;fontStyle=1;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
            elif el["type"] == "actor_ext":
                style = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#475569;fillColor=#F1F5F9;strokeWidth=1.5;fontFamily=Helvetica;fontSize=11;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
            elif el["type"] == "usecase":
                style = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#0F172A;fillColor=#FFFFFF;strokeWidth=1.2;fontColor=#0F172A;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
            elif el["type"] == "usecase_sub":
                style = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#2563EB;fillColor=#EFF6FF;strokeWidth=1.2;fontColor=#1E3A8A;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
            elif el["type"] == "usecase_box":
                style = "rounded=1;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#2563EB;fillColor=#EFF6FF;strokeWidth=1.5;fontColor=#1E3A8A;arcSize=12;"
                lines.append(f'        <mxCell id="{eid}" value="{lbl}" style="{style}" vertex="1" parent="1">')
                lines.append(f'          <mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />')
                lines.append('        </mxCell>')
        
        # Edges
        edge_count = 0
        for ed in diag["edges"]:
            edge_count += 1
            src = ed["source"]
            tgt = ed["target"]
            etype = ed["type"]
            
            if etype == "solid":
                style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#334155;strokeWidth=1.2;endArrow=classic;endFill=1;"
                lines.append(f'        <mxCell id="e_{edge_count}" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')
            elif etype == "include":
                val = "&amp;laquo;include&amp;raquo;"
                style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#64748B;dashed=1;endArrow=open;fontSize=11;fontColor=#475569;"
                lines.append(f'        <mxCell id="e_{edge_count}" value="{val}" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')
            elif etype == "extend":
                val = "&amp;laquo;extend&amp;raquo;"
                style = "edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;strokeColor=#64748B;dashed=1;endArrow=open;fontSize=11;fontColor=#475569;"
                lines.append(f'        <mxCell id="e_{edge_count}" value="{val}" style="{style}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')
        
        lines.append('      </root>')
        lines.append('    </mxGraphModel>')
        lines.append('  </diagram>')
    
    lines.append('</mxfile>')
    return '\n'.join(lines)

xml_content = build_drawio_xml()
output_path = r"d:\Technology-Ecommerce-Application\docs\diagrams\TechStore_UseCases.drawio"
with open(output_path, "w", encoding="utf-8") as f:
    f.write(xml_content)

print(f"Generated TechStore_UseCases.drawio with {len(diagrams_data)} pages, total length: {len(xml_content)} chars")

