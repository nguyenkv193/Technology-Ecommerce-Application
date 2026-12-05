import xml.etree.ElementTree as ET

# Generate Clean UML Use Case Diagram for Admin Portal (Gộp chung toàn bộ chức năng Admin)
mxGraphModel = ET.Element('mxGraphModel', {
    'dx': '1000', 'dy': '700', 'grid': '1', 'gridSize': '10', 'guides': '1',
    'tooltips': '1', 'connect': '1', 'arrows': '1', 'fold': '1', 'page': '1',
    'pageScale': '1', 'pageWidth': '1000', 'pageHeight': '700', 'math': '0', 'shadow': '0'
})
root = ET.SubElement(mxGraphModel, 'root')
ET.SubElement(root, 'mxCell', {'id': '0'})
ET.SubElement(root, 'mxCell', {'id': '1', 'parent': '0'})

def add_cell(id, value, style, x, y, w, h, parent="1"):
    cell = ET.SubElement(root, 'mxCell', {
        'id': id, 'value': value, 'style': style, 'vertex': '1', 'parent': parent
    })
    ET.SubElement(cell, 'mxGeometry', {
        'x': str(x), 'y': str(y), 'width': str(w), 'height': str(h), 'as': 'geometry'
    })
    return cell

def add_edge(id, source, target, style, value="", parent="1", exitX=None, exitY=None, entryX=None, entryY=None):
    edge_style = style
    if exitX is not None and exitY is not None:
        edge_style += f"exitX={exitX};exitY={exitY};exitDx=0;exitDy=0;"
    if entryX is not None and entryY is not None:
        edge_style += f"entryX={entryX};entryY={entryY};entryDx=0;entryDy=0;"
        
    edge = ET.SubElement(root, 'mxCell', {
        'id': id, 'value': value, 'style': edge_style, 'edge': '1', 'source': source, 'target': target, 'parent': parent
    })
    ET.SubElement(edge, 'mxGeometry', {'relative': '1', 'as': 'geometry'})
    return edge

# 1. Header Title
add_cell('title_head', '<b><font face="Times New Roman" style="font-size: 19px;">2.2.9. Biểu đồ Use Case Phân hệ Quản trị (Admin Portal)</font></b>',
         'text;html=1;align=left;verticalAlign=middle;resizable=0;points=[];autosize=1;strokeColor=none;fillColor=none;',
         60, 25, 450, 35)

# 2. System Boundary Box
add_cell('system_box', 'Phân hệ Quản trị (Admin Portal)',
         'shape=rect;rounded=0;whiteSpace=wrap;html=1;verticalAlign=top;fontStyle=1;fontSize=14;fontFamily=Arial;strokeColor=#000000;strokeWidth=1.5;fillColor=#FFFFFF;spacingTop=10;fontColor=#000000;',
         220, 75, 560, 530)

# ================= ACTOR BÊN TRÁI =================
# Quản trị viên (Admin)
add_cell('act_admin', '<b>Quản trị viên</b><br>(Admin)',
         'shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.5;fontFamily=Arial;fontSize=13;fontStyle=1;fontColor=#000000;',
         80, 290, 48, 85)

# ================= USE CASES =================
uc_style = 'ellipse;whiteSpace=wrap;html=1;strokeColor=#000000;fillColor=#FFFFFF;strokeWidth=1.3;fontFamily=Arial;fontSize=13;fontColor=#000000;align=center;'

# --- CỘT 1 (x = 265, w = 205) ---
# UC 1: Quản lý danh mục & thương hiệu
add_cell('uc_cat', 'Quản lý danh mục<br>& thương hiệu', uc_style, 265, 105, 205, 50)

# UC 2: Quản lý sản phẩm (Core)
add_cell('uc_prod', '<b>Quản lý sản phẩm</b>', uc_style, 265, 190, 205, 50)

# UC 3: Quản lý & xử lý đơn hàng
add_cell('uc_order', 'Quản lý & xử lý<br>đơn hàng', uc_style, 265, 275, 205, 50)

# UC 4: Quản lý tài khoản khách hàng
add_cell('uc_user', 'Quản lý tài khoản<br>khách hàng', uc_style, 265, 360, 205, 50)

# UC 5: Thống kê doanh thu & báo cáo
add_cell('uc_stats', 'Thống kê doanh thu<br>& báo cáo', uc_style, 265, 445, 205, 50)

# UC 6: Đồng bộ dữ liệu tìm kiếm
add_cell('uc_sync', 'Đồng bộ dữ liệu<br>tìm kiếm', uc_style, 265, 530, 205, 50)

# --- CỘT 2 (x = 535, w = 210) ---
# UC 7: Cấu hình biến thể SKU & tồn kho (Include từ Quản lý sản phẩm)
add_cell('uc_sku', 'Cấu hình biến thể (SKU)<br>& quản lý tồn kho', uc_style, 535, 190, 215, 50)

# ================= CONNECTIONS =================
solid_line = 'edgeStyle=none;rounded=0;html=1;endArrow=none;strokeColor=#000000;strokeWidth=1.2;'
include_style = 'edgeStyle=none;rounded=0;html=1;dashed=1;endArrow=open;endFill=0;endSize=8;strokeColor=#000000;strokeWidth=1.2;fontFamily=Arial;fontSize=11.5;fontColor=#000000;'

# Admin -> 6 usecase cột 1
add_edge('e_a_cat', 'act_admin', 'uc_cat', solid_line, exitX=1, exitY=0.25, entryX=0, entryY=0.5)
add_edge('e_a_prod', 'act_admin', 'uc_prod', solid_line, exitX=1, exitY=0.35, entryX=0, entryY=0.5)
add_edge('e_a_order', 'act_admin', 'uc_order', solid_line, exitX=1, exitY=0.45, entryX=0, entryY=0.5)
add_edge('e_a_user', 'act_admin', 'uc_user', solid_line, exitX=1, exitY=0.55, entryX=0, entryY=0.5)
add_edge('e_a_stats', 'act_admin', 'uc_stats', solid_line, exitX=1, exitY=0.65, entryX=0, entryY=0.5)
add_edge('e_a_sync', 'act_admin', 'uc_sync', solid_line, exitX=1, exitY=0.75, entryX=0, entryY=0.5)

# Quản lý sản phẩm ..> Cấu hình biến thể SKU : <<include>> (đường ngang thẳng tắp)
add_edge('e_inc_sku', 'uc_prod', 'uc_sku', include_style, value='&laquo;include&raquo;', exitX=1, exitY=0.5, entryX=0, entryY=0.5)

# Write output
xml_str = ET.tostring(mxGraphModel, encoding='utf-8').decode('utf-8')

full_file = f'''<mxfile host="Electron" modified="2026-11-21T00:20:00.000Z" agent="Antigravity" version="21.0.0" type="device">
  <diagram id="techstore-admin-usecase" name="2.2.9. Biểu đồ Use Case Phân hệ Quản trị (Admin Portal)">
    {xml_str}
  </diagram>
</mxfile>'''

with open('docs/diagrams/TechStore_UseCase_Admin.drawio', 'w', encoding='utf-8') as f:
    f.write(full_file.strip())

with open('docs/diagrams/model_admin_clean.xml', 'w', encoding='utf-8') as f:
    f.write(xml_str.strip())

print("SUCCESS: Admin usecase generated.")
