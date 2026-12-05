# -*- coding: utf-8 -*-
import os

def escape_xml(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;").replace("'", "&apos;")

def build_fdd_diagram():
    # 5 columns layout
    # Canvas size: 1560 x 680
    
    col_w = 250
    gap = 40
    start_x = 60
    
    modules = [
        {
            "code": "1.0",
            "title": "1.0 Quản lý Người dùng &amp; Xác thực",
            "items": [
                "1.1 Đăng ký tài khoản người dùng",
                "1.2 Đăng nhập (Mật khẩu &amp; Google)",
                "1.3 Tự động gia hạn phiên (JWT Token)",
                "1.4 Quản lý sổ địa chỉ giao hàng",
                "1.5 Cập nhật hồ sơ &amp; đổi mật khẩu"
            ]
        },
        {
            "code": "2.0",
            "title": "2.0 Quản lý Sản phẩm &amp; Tìm kiếm",
            "items": [
                "2.1 Duyệt danh mục sản phẩm phân cấp",
                "2.2 Xem chi tiết sản phẩm &amp; SKU",
                "2.3 Tìm kiếm thông minh (Elasticsearch)",
                "2.4 Lọc đa tiêu chí (Giá, Hãng, Cấu hình)",
                "2.5 Cơ chế tìm kiếm dự phòng (JPA)"
            ]
        },
        {
            "code": "3.0",
            "title": "3.0 Quản lý Giỏ hàng &amp; Thanh toán",
            "items": [
                "3.1 Quản lý giỏ hàng &amp; kiểm tra tồn kho",
                "3.2 Đặt mua hàng &amp; xác nhận địa chỉ",
                "3.3 Thanh toán trực tuyến (Cổng VNPay)",
                "3.4 Thanh toán khi nhận hàng (COD)",
                "3.5 Theo dõi tiến độ &amp; lịch sử đơn hàng"
            ]
        },
        {
            "code": "4.0",
            "title": "4.0 Gợi ý AI &amp; Tương tác người dùng",
            "items": [
                "4.1 Ghi nhận hành vi (Implicit Logs)",
                "4.2 Gợi ý sản phẩm tương tự (Content)",
                "4.3 Gợi ý cá nhân hóa (Collaborative)",
                "4.4 Đánh giá điểm sao &amp; viết nhận xét",
                "4.5 Quản lý danh sách yêu thích (Wishlist)"
            ]
        },
        {
            "code": "5.0",
            "title": "5.0 Quản trị Hệ thống &amp; Thống kê",
            "items": [
                "5.1 Quản lý thương hiệu &amp; danh mục",
                "5.2 Quản lý danh mục sản phẩm &amp; SKU",
                "5.3 Tiếp nhận &amp; cập nhật tiến độ đơn",
                "5.4 Quản lý danh sách tài khoản khách",
                "5.5 Đồng bộ dữ liệu tìm kiếm (Outbox)",
                "5.6 Báo cáo doanh số &amp; thống kê bán hàng"
            ]
        }
    ]

    lines = []
    lines.append('<mxfile host="Electron" modified="2026-11-05T13:30:00.000Z" agent="Antigravity" version="21.0.0" type="device">')
    lines.append('  <diagram id="techstore-fdd-hierarchy" name="Sơ đồ phân cấp chức năng TechStore">')
    lines.append('    <mxGraphModel dx="1600" dy="1000" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="1560" pageHeight="680" math="0" shadow="0">')
    lines.append('      <root>')
    lines.append('        <mxCell id="0" />')
    lines.append('        <mxCell id="1" parent="0" />')

    # Root Node (Level 0)
    root_w = 440
    root_h = 54
    total_span = 5 * col_w + 4 * gap # 1250 + 160 = 1410
    root_x = int(start_x + total_span / 2 - root_w / 2) # centered over all 5 columns: 60 + 705 - 220 = 545
    root_y = 40
    style_root = "rounded=1;whiteSpace=wrap;html=1;arcSize=10;fillColor=#FFFFFF;strokeColor=#000000;strokeWidth=2;fontColor=#000000;fontStyle=1;fontSize=14;fontFamily=Helvetica;"
    lines.append(f'        <mxCell id="root" value="HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ TECHSTORE" style="{style_root}" vertex="1" parent="1">')
    lines.append(f'          <mxGeometry x="{root_x}" y="{root_y}" width="{root_w}" height="{root_h}" as="geometry" />')
    lines.append('        </mxCell>')

    edge_id = 0
    l1_y = 150
    l1_h = 48
    
    for idx, mod in enumerate(modules):
        col_x = start_x + idx * (col_w + gap)
        mod_id = f"mod_{idx+1}"
        mod_title = mod["title"]

        # Level 1 Node
        style_l1 = "rounded=1;whiteSpace=wrap;html=1;arcSize=8;fillColor=#FFFFFF;strokeColor=#000000;strokeWidth=1.6;fontColor=#000000;fontStyle=1;fontSize=12;fontFamily=Helvetica;"
        lines.append(f'        <mxCell id="{mod_id}" value="{mod_title}" style="{style_l1}" vertex="1" parent="1">')
        lines.append(f'          <mxGeometry x="{col_x}" y="{l1_y}" width="{col_w}" height="{l1_h}" as="geometry" />')
        lines.append('        </mxCell>')

        # Edge from Root to Level 1
        edge_id += 1
        style_edge_root = "edgeStyle=orthogonalEdgeStyle;rounded=0;html=1;exitX=0.5;exitY=1;exitDx=0;exitDy=0;entryX=0.5;entryY=0;entryDx=0;entryDy=0;strokeColor=#000000;strokeWidth=1.3;endArrow=none;"
        lines.append(f'        <mxCell id="e_r_{edge_id}" style="{style_edge_root}" edge="1" source="root" target="{mod_id}" parent="1">')
        lines.append('          <mxGeometry relative="1" as="geometry" />')
        lines.append('        </mxCell>')

        # Children (Level 2)
        child_w = 210
        child_h = 38
        child_gap = 14
        child_start_y = l1_y + l1_h + 30
        child_x = col_x + (col_w - child_w) # 250 - 210 = 40px left gap for vertical spine

        # Spine line exits from Level 1 bottom at x = col_x + 18 (exitX = 18 / 250 = 0.072)
        spine_exit_x = round(18.0 / col_w, 3)

        for c_idx, item in enumerate(mod["items"]):
            c_id = f"c_{idx+1}_{c_idx+1}"
            c_y = child_start_y + c_idx * (child_h + child_gap)
            style_c = "rounded=1;whiteSpace=wrap;html=1;arcSize=6;fillColor=#FFFFFF;strokeColor=#000000;strokeWidth=1.1;fontColor=#000000;fontSize=11.5;fontFamily=Helvetica;align=left;spacingLeft=10;"
            lines.append(f'        <mxCell id="{c_id}" value="{item}" style="{style_c}" vertex="1" parent="1">')
            lines.append(f'          <mxGeometry x="{child_x}" y="{c_y}" width="{child_w}" height="{child_h}" as="geometry" />')
            lines.append('        </mxCell>')

            # Edge from Level 1 to Child (orthogonal left-hung branch)
            edge_id += 1
            style_edge_child = f"edgeStyle=orthogonalEdgeStyle;rounded=0;html=1;exitX={spine_exit_x};exitY=1;exitDx=0;exitDy=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;strokeColor=#000000;strokeWidth=1.1;endArrow=none;"
            lines.append(f'        <mxCell id="e_c_{edge_id}" style="{style_edge_child}" edge="1" source="{mod_id}" target="{c_id}" parent="1">')
            lines.append('          <mxGeometry relative="1" as="geometry" />')
            lines.append('        </mxCell>')

    lines.append('      </root>')
    lines.append('    </mxGraphModel>')
    lines.append('  </diagram>')
    lines.append('</mxfile>')

    return "\n".join(lines)

if __name__ == "__main__":
    xml_str = build_fdd_diagram()
    out_path = r"d:\Technology-Ecommerce-Application\docs\diagrams\TechStore_FDD.drawio"
    with open(out_path, "w", encoding="utf-8") as f:
        f.write(xml_str)
    print(f"Created {out_path} successfully ({len(xml_str)} bytes)")

