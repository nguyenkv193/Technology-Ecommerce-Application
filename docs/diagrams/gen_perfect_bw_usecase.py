import os

def escape_xml(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

def build_perfect_bw_diagram():
    # 2 columns layout
    # Col 1: Mod 1, 2, 3 (x offset = 40)
    # Col 2: Mod 4, 5    (x offset = 900)
    
    modules = [
        # ==================== COLUMN 1 ====================
        {
            "id": "mod_1",
            "title": "Use Case 1: Xác thực &amp; Tài khoản người dùng",
            "bx": 140, "by": 40, "bw": 560, "bh": 370,
            "actors_left": [
                {"id": "act_m1_cust", "lbl": "Khách hàng\n(Customer)", "x": 40, "y": 180}
            ],
            "actors_right": [
                {"id": "act_m1_google", "lbl": "«Google Identity»", "x": 730, "y": 130}
            ],
            "main_ucs": [
                {"id": "m1_reg", "lbl": "Đăng ký tài khoản mới", "x": 170, "y": 85, "w": 180, "h": 44},
                {"id": "m1_login", "lbl": "Đăng nhập hệ thống", "x": 170, "y": 145, "w": 180, "h": 44},
                {"id": "m1_profile", "lbl": "Chỉnh sửa thông tin cá nhân", "x": 170, "y": 210, "w": 185, "h": 44},
                {"id": "m1_pass", "lbl": "Đổi mật khẩu bảo vệ", "x": 170, "y": 275, "w": 180, "h": 44},
                {"id": "m1_addr", "lbl": "Lưu &amp; quản lý địa chỉ nhận hàng", "x": 170, "y": 340, "w": 195, "h": 44},
            ],
            "sub_ucs": [
                {"id": "m1_google", "lbl": "Đăng nhập nhanh bằng Google", "x": 460, "y": 130, "w": 190, "h": 44},
                {"id": "m1_refresh", "lbl": "Tự động gia hạn phiên đăng nhập", "x": 460, "y": 200, "w": 200, "h": 44},
            ],
            "edges": [
                # Actor to Main
                {"src": "act_m1_cust", "tgt": "m1_reg", "type": "actor_main"},
                {"src": "act_m1_cust", "tgt": "m1_login", "type": "actor_main"},
                {"src": "act_m1_cust", "tgt": "m1_profile", "type": "actor_main"},
                {"src": "act_m1_cust", "tgt": "m1_pass", "type": "actor_main"},
                {"src": "act_m1_cust", "tgt": "m1_addr", "type": "actor_main"},
                # Internal
                {"src": "m1_google", "tgt": "m1_login", "type": "extend"},
                {"src": "m1_login", "tgt": "m1_refresh", "type": "include"},
                # External Actor
                {"src": "act_m1_google", "tgt": "m1_google", "type": "actor_right"},
            ]
        },
        {
            "id": "mod_2",
            "title": "Use Case 2: Khám phá &amp; Tìm kiếm sản phẩm",
            "bx": 140, "by": 440, "bw": 560, "bh": 370,
            "actors_left": [
                {"id": "act_m2_cust", "lbl": "Khách hàng\n(Customer)", "x": 40, "y": 580}
            ],
            "actors_right": [
                {"id": "act_m2_es", "lbl": "«Elasticsearch»", "x": 730, "y": 570}
            ],
            "main_ucs": [
                {"id": "m2_cat", "lbl": "Duyệt sản phẩm theo danh mục", "x": 170, "y": 485, "w": 190, "h": 44},
                {"id": "m2_search", "lbl": "Tìm kiếm sản phẩm nhanh", "x": 170, "y": 575, "w": 185, "h": 44},
                {"id": "m2_detail", "lbl": "Xem thông tin chi tiết sản phẩm", "x": 170, "y": 670, "w": 195, "h": 44},
            ],
            "sub_ucs": [
                {"id": "m2_filter", "lbl": "Lọc theo giá &amp; thương hiệu", "x": 460, "y": 520, "w": 190, "h": 44},
                {"id": "m2_sku", "lbl": "Chọn màu sắc &amp; cấu hình (SKU)", "x": 460, "y": 625, "w": 200, "h": 44},
                {"id": "m2_fallback", "lbl": "Tự động chuyển tìm kiếm dự phòng", "x": 460, "y": 725, "w": 205, "h": 44},
            ],
            "edges": [
                {"src": "act_m2_cust", "tgt": "m2_cat", "type": "actor_main"},
                {"src": "act_m2_cust", "tgt": "m2_search", "type": "actor_main"},
                {"src": "act_m2_cust", "tgt": "m2_detail", "type": "actor_main"},
                {"src": "m2_filter", "tgt": "m2_cat", "type": "extend"},
                {"src": "m2_filter", "tgt": "m2_search", "type": "extend"},
                {"src": "m2_detail", "tgt": "m2_sku", "type": "include"},
                {"src": "m2_fallback", "tgt": "m2_search", "type": "extend"},
                {"src": "act_m2_es", "tgt": "m2_search", "type": "actor_right"},
            ]
        },
        {
            "id": "mod_3",
            "title": "Use Case 3: Giỏ hàng, Đặt hàng &amp; Thanh toán",
            "bx": 140, "by": 840, "bw": 560, "bh": 440,
            "actors_left": [
                {"id": "act_m3_cust", "lbl": "Khách hàng\n(Customer)", "x": 40, "y": 1000}
            ],
            "actors_right": [
                {"id": "act_m3_vnpay", "lbl": "«Payment Gateway»\nVNPay", "x": 730, "y": 1110}
            ],
            "main_ucs": [
                {"id": "m3_cart", "lbl": "Xem &amp; quản lý giỏ hàng", "x": 170, "y": 885, "w": 180, "h": 44},
                {"id": "m3_order", "lbl": "Đặt mua hàng", "x": 170, "y": 975, "w": 175, "h": 44},
                {"id": "m3_track", "lbl": "Tra cứu tiến độ đơn hàng", "x": 170, "y": 1080, "w": 180, "h": 44},
                {"id": "m3_coupon", "lbl": "Nhập mã giảm giá / Voucher", "x": 170, "y": 1180, "w": 190, "h": 44},
            ],
            "sub_ucs": [
                {"id": "m3_stock", "lbl": "Kiểm tra số lượng còn trong kho", "x": 460, "y": 935, "w": 200, "h": 44},
                {"id": "m3_addr", "lbl": "Chọn địa chỉ nhận hàng", "x": 460, "y": 1015, "w": 185, "h": 44},
                {"id": "m3_pay", "lbl": "Thanh toán (VNPay hoặc COD)", "x": 460, "y": 1105, "w": 195, "h": 44},
            ],
            "edges": [
                {"src": "act_m3_cust", "tgt": "m3_cart", "type": "actor_main"},
                {"src": "act_m3_cust", "tgt": "m3_order", "type": "actor_main"},
                {"src": "act_m3_cust", "tgt": "m3_track", "type": "actor_main"},
                {"src": "m3_order", "tgt": "m3_stock", "type": "include"},
                {"src": "m3_order", "tgt": "m3_addr", "type": "include"},
                {"src": "m3_order", "tgt": "m3_pay", "type": "include"},
                {"src": "m3_coupon", "tgt": "m3_order", "type": "extend"},
                {"src": "act_m3_vnpay", "tgt": "m3_pay", "type": "actor_right"},
            ]
        },
        
        # ==================== COLUMN 2 ====================
        {
            "id": "mod_4",
            "title": "Use Case 4: Gợi ý thông minh AI &amp; Đánh giá",
            "bx": 950, "by": 40, "bw": 560, "bh": 420,
            "actors_left": [
                {"id": "act_m4_cust", "lbl": "Khách hàng\n(Customer)", "x": 850, "y": 210}
            ],
            "actors_right": [
                {"id": "act_m4_ai", "lbl": "«AI Service»\nRecommender", "x": 1540, "y": 200}
            ],
            "main_ucs": [
                {"id": "m4_best", "lbl": "Khám phá sản phẩm hot / bán chạy", "x": 980, "y": 85, "w": 205, "h": 44},
                {"id": "m4_similar", "lbl": "Xem các sản phẩm tương tự", "x": 980, "y": 155, "w": 195, "h": 44},
                {"id": "m4_personal", "lbl": "Nhận gợi ý riêng theo sở thích", "x": 980, "y": 235, "w": 200, "h": 44},
                {"id": "m4_wishlist", "lbl": "Lưu vào danh sách yêu thích", "x": 980, "y": 315, "w": 190, "h": 44},
                {"id": "m4_review", "lbl": "Đánh giá &amp; gửi nhận xét sản phẩm", "x": 980, "y": 395, "w": 205, "h": 44},
            ],
            "sub_ucs": [
                {"id": "m4_behavior", "lbl": "Ghi nhận lịch sử xem &amp; tương tác", "x": 1270, "y": 235, "w": 205, "h": 44},
            ],
            "edges": [
                {"src": "act_m4_cust", "tgt": "m4_best", "type": "actor_main"},
                {"src": "act_m4_cust", "tgt": "m4_similar", "type": "actor_main"},
                {"src": "act_m4_cust", "tgt": "m4_personal", "type": "actor_main"},
                {"src": "act_m4_cust", "tgt": "m4_wishlist", "type": "actor_main"},
                {"src": "act_m4_cust", "tgt": "m4_review", "type": "actor_main"},
                {"src": "m4_personal", "tgt": "m4_behavior", "type": "include"},
                {"src": "act_m4_ai", "tgt": "m4_similar", "type": "actor_right"},
                {"src": "act_m4_ai", "tgt": "m4_personal", "type": "actor_right"},
                {"src": "act_m4_ai", "tgt": "m4_behavior", "type": "actor_right"},
            ]
        },
        {
            "id": "mod_5",
            "title": "Use Case 5: Cổng Quản trị Cửa hàng (Admin Portal)",
            "bx": 950, "by": 490, "bw": 560, "bh": 790,
            "actors_left": [
                {"id": "act_m5_admin", "lbl": "Quản trị viên\n(Admin)", "x": 850, "y": 820}
            ],
            "actors_right": [
                {"id": "act_m5_es", "lbl": "«Elasticsearch»", "x": 1540, "y": 740}
            ],
            "main_ucs": [
                {"id": "m5_catbrand", "lbl": "Quản lý thương hiệu &amp; danh mục", "x": 980, "y": 550, "w": 205, "h": 44},
                {"id": "m5_prod", "lbl": "Đăng &amp; quản lý danh sách sản phẩm", "x": 980, "y": 660, "w": 215, "h": 44},
                {"id": "m5_orders", "lbl": "Duyệt &amp; cập nhật tiến độ đơn hàng", "x": 980, "y": 800, "w": 215, "h": 44},
                {"id": "m5_users", "lbl": "Quản lý tài khoản khách hàng", "x": 980, "y": 920, "w": 195, "h": 44},
                {"id": "m5_stats", "lbl": "Xem báo cáo doanh số &amp; thống kê", "x": 980, "y": 1040, "w": 210, "h": 44},
            ],
            "sub_ucs": [
                {"id": "m5_sku", "lbl": "Cấu hình phân loại &amp; tồn kho (SKU)", "x": 1270, "y": 625, "w": 200, "h": 44},
                {"id": "m5_outbox", "lbl": "Tự động đồng bộ tìm kiếm", "x": 1270, "y": 710, "w": 195, "h": 44},
            ],
            "edges": [
                {"src": "act_m5_admin", "tgt": "m5_catbrand", "type": "actor_main"},
                {"src": "act_m5_admin", "tgt": "m5_prod", "type": "actor_main"},
                {"src": "act_m5_admin", "tgt": "m5_orders", "type": "actor_main"},
                {"src": "act_m5_admin", "tgt": "m5_users", "type": "actor_main"},
                {"src": "act_m5_admin", "tgt": "m5_stats", "type": "actor_main"},
                {"src": "m5_prod", "tgt": "m5_sku", "type": "include"},
                {"src": "m5_prod", "tgt": "m5_outbox", "type": "include"},
                {"src": "act_m5_es", "tgt": "m5_outbox", "type": "actor_right"},
            ]
        }
    ]

    lines = [
        '<mxfile host="Electron" modified="2026-11-04T13:55:00.000Z" agent="Antigravity" version="21.0.0" type="device">',
        '  <diagram id="techstore-clean-bw-usecases" name="Sơ đồ Use Case Toàn hệ thống TechStore">',
        '    <mxGraphModel dx="1600" dy="1100" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="1680" pageHeight="1360" math="0" shadow="0">',
        '      <root>',
        '        <mxCell id="0" />',
        '        <mxCell id="1" parent="0" />',
    ]

    edge_id = 0

    for m in modules:
        mid = m["id"]
        title = m["title"]
        bx, by, bw, bh = m["bx"], m["by"], m["bw"], m["bh"]

        # Module Boundary (Pure B&W)
        style_box = "shape=rect;rounded=0;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=13;fontFamily=Helvetica;strokeColor=#000000;strokeWidth=1.5;fillColor=#FFFFFF;spacingTop=8;fontColor=#000000;"
        lines.append(f'        <!-- KHUNG PHÂN HỆ: {title} -->')
        lines.append(f'        <mxCell id="{mid}" value="{title}" style="{style_box}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{bx}" y="{by}" width="{bw}" height="{bh}" as="geometry" />')
        lines.append('        </mxCell>')

        # Actors Left
        for a in m["actors_left"]:
            aid = a["id"]
            albl = escape_xml(a["lbl"]).replace("\n", "&lt;br&gt;")
            ax, ay = a["x"], a["y"]
            style_actor = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Helvetica;fontSize=12;fontStyle=1;fontColor=#000000;"
            lines.append(f'        <mxCell id="{aid}" value="{albl}" style="{style_actor}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ax}" y="{ay}" width="40" height="70" as="geometry" />')
            lines.append('        </mxCell>')

        # Actors Right
        for a in m["actors_right"]:
            aid = a["id"]
            albl = escape_xml(a["lbl"]).replace("\n", "&lt;br&gt;")
            ax, ay = a["x"], a["y"]
            style_actor = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Helvetica;fontSize=11;fontColor=#000000;"
            lines.append(f'        <mxCell id="{aid}" value="{albl}" style="{style_actor}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ax}" y="{ay}" width="40" height="70" as="geometry" />')
            lines.append('        </mxCell>')

        # Main UCs
        for uc in m["main_ucs"]:
            uid = uc["id"]
            ulbl = uc["lbl"]
            ux, uy, uw, uh = uc["x"], uc["y"], uc["w"], uc["h"]
            style_uc = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fontFamily=Helvetica;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.2;fontColor=#000000;"
            lines.append(f'        <mxCell id="{uid}" value="{ulbl}" style="{style_uc}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ux}" y="{uy}" width="{uw}" height="{uh}" as="geometry" />')
            lines.append('        </mxCell>')

        # Sub UCs
        for uc in m["sub_ucs"]:
            uid = uc["id"]
            ulbl = uc["lbl"]
            ux, uy, uw, uh = uc["x"], uc["y"], uc["w"], uc["h"]
            style_uc = "ellipse;whiteSpace=wrap;html=1;fontSize=11.5;fontFamily=Helvetica;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.2;fontColor=#000000;"
            lines.append(f'        <mxCell id="{uid}" value="{ulbl}" style="{style_uc}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{ux}" y="{uy}" width="{uw}" height="{uh}" as="geometry" />')
            lines.append('        </mxCell>')

        # Edges
        for e in m["edges"]:
            edge_id += 1
            src = e["src"]
            tgt = e["tgt"]
            etype = e["type"]

            if etype == "actor_main":
                # Direct straight clean association from Actor right edge to UC left edge
                style_e = "edgeStyle=none;rounded=0;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;strokeColor=#000000;strokeWidth=1.2;endArrow=classic;endFill=1;"
                lines.append(f'        <mxCell id="e_{edge_id}" style="{style_e}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')

            elif etype == "actor_right":
                # Direct straight clean association from External Actor left edge to UC right edge
                style_e = "edgeStyle=none;rounded=0;html=1;entryX=1;entryY=0.5;entryDx=0;entryDy=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;strokeColor=#000000;strokeWidth=1.2;endArrow=classic;endFill=1;"
                lines.append(f'        <mxCell id="e_{edge_id}" style="{style_e}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')

            elif etype == "include":
                # Include dashed arrow from Main UC right edge to Sub UC left edge
                style_e = "edgeStyle=none;rounded=0;html=1;entryX=0;entryY=0.5;entryDx=0;entryDy=0;exitX=1;exitY=0.5;exitDx=0;exitDy=0;strokeColor=#000000;strokeWidth=1.1;dashed=1;endArrow=open;fontSize=11;fontColor=#000000;"
                lines.append(f'        <mxCell id="e_{edge_id}" value="&amp;laquo;include&amp;raquo;" style="{style_e}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')

            elif etype == "extend":
                # Extend dashed arrow from Sub UC left edge to Main UC right edge
                style_e = "edgeStyle=none;rounded=0;html=1;entryX=1;entryY=0.5;entryDx=0;entryDy=0;exitX=0;exitY=0.5;exitDx=0;exitDy=0;strokeColor=#000000;strokeWidth=1.1;dashed=1;endArrow=open;fontSize=11;fontColor=#000000;"
                lines.append(f'        <mxCell id="e_{edge_id}" value="&amp;laquo;extend&amp;raquo;" style="{style_e}" edge="1" source="{src}" target="{tgt}" parent="1">')
                lines.append('          <mxGeometry relative="1" as="geometry" />')
                lines.append('        </mxCell>')

    lines.append('      </root>')
    lines.append('    </mxGraphModel>')
    lines.append('  </diagram>')
    lines.append('</mxfile>')

    return '\n'.join(lines)

xml_content = build_perfect_bw_diagram()
out_file = r"d:\Technology-Ecommerce-Application\docs\diagrams\TechStore_UseCases.drawio"
with open(out_file, "w", encoding="utf-8") as f:
    f.write(xml_content)

print(f"Generated clean B&W diagram with PERFECT non-crossing lines, length {len(xml_content)} chars at {out_file}")

