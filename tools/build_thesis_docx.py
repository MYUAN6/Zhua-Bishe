from __future__ import annotations

import argparse
import json
import math
import os
import tempfile
import zipfile
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Inches, Pt, RGBColor
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(r"G:\RUOYIBISHE")
SOURCE = Path(
    r"F:\Desktop\王浩宇论文\01-22302092009-王浩宇-指导教师华珊珊-基于Springboot+vue的电商平台供应链管理系统（半成品）-.docx"
)
OUT_DIR = ROOT / "论文输出"
FIG_DIR = OUT_DIR / "figures"
OUT_DOCX = OUT_DIR / "基于SpringBoot+Vue的电商平台供应链管理系统的设计与实现-定稿.docx"


CN_FONT = "宋体"
HEI_FONT = "黑体"
EN_FONT = "Times New Roman"


def find_font() -> str:
    candidates = [
        r"C:\Windows\Fonts\msyh.ttc",
        r"C:\Windows\Fonts\simhei.ttf",
        r"C:\Windows\Fonts\simsun.ttc",
        r"C:\Windows\Fonts\msyh.ttf",
    ]
    for item in candidates:
        if Path(item).exists():
            return item
    return ""


FONT_PATH = find_font()


def pil_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    if FONT_PATH:
        return ImageFont.truetype(FONT_PATH, size=size)
    return ImageFont.load_default()


def set_run_font(run, size: float = 12, bold: bool = False, name: str = CN_FONT):
    run.font.name = EN_FONT if name == EN_FONT else name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    run._element.rPr.rFonts.set(qn("w:ascii"), EN_FONT if name != CN_FONT else EN_FONT)
    run._element.rPr.rFonts.set(qn("w:hAnsi"), EN_FONT if name != CN_FONT else EN_FONT)
    run.font.size = Pt(size)
    run.bold = bold


def set_paragraph_format(paragraph, first_line: bool = True, align=None, after: float = 0):
    fmt = paragraph.paragraph_format
    fmt.line_spacing_rule = WD_LINE_SPACING.ONE_POINT_FIVE
    fmt.space_before = Pt(0)
    fmt.space_after = Pt(after)
    if first_line:
        fmt.first_line_indent = Cm(0.74)
    if align is not None:
        paragraph.alignment = align


def clear_paragraph(paragraph):
    for run in list(paragraph.runs):
        paragraph._p.remove(run._r)


def write_paragraph(paragraph, text: str, size: float = 12, bold: bool = False, font: str = CN_FONT):
    clear_paragraph(paragraph)
    run = paragraph.add_run(text)
    set_run_font(run, size=size, bold=bold, name=font)
    return paragraph


def add_body(doc: Document, text: str):
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=True, after=0)
    for part in text.split("\n"):
        if p.runs:
            p.add_run("\n")
        run = p.add_run(part)
        set_run_font(run, 12, False, CN_FONT)
    return p


def add_body_many(doc: Document, paragraphs: list[str]):
    for text in paragraphs:
        add_body(doc, text)


def add_center(doc: Document, text: str, size: float = 12, bold: bool = False, font: str = CN_FONT):
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=False, align=WD_ALIGN_PARAGRAPH.CENTER, after=0)
    run = p.add_run(text)
    set_run_font(run, size=size, bold=bold, name=font)
    return p


def add_chapter(doc: Document, title: str):
    p = doc.add_paragraph(style="Heading 1")
    set_paragraph_format(p, first_line=False, align=WD_ALIGN_PARAGRAPH.CENTER, after=6)
    run = p.add_run(title)
    set_run_font(run, 15, True, HEI_FONT)
    return p


def add_h2(doc: Document, title: str):
    p = doc.add_paragraph(style="Heading 2")
    set_paragraph_format(p, first_line=False, after=4)
    run = p.add_run(title)
    set_run_font(run, 14, True, HEI_FONT)
    return p


def add_h3(doc: Document, title: str):
    p = doc.add_paragraph(style="Heading 3")
    set_paragraph_format(p, first_line=False, after=2)
    run = p.add_run(title)
    set_run_font(run, 12, True, HEI_FONT)
    return p


def add_table_caption(doc: Document, title: str):
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=False, align=WD_ALIGN_PARAGRAPH.CENTER, after=2)
    run = p.add_run(title)
    set_run_font(run, 10.5, False, CN_FONT)
    return p


def add_figure_caption(doc: Document, title: str):
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=False, align=WD_ALIGN_PARAGRAPH.CENTER, after=4)
    run = p.add_run(title)
    set_run_font(run, 10.5, False, CN_FONT)
    return p


def set_cell_text(cell, text: str, bold: bool = False, size: float = 9.5, align=None):
    cell.text = ""
    p = cell.paragraphs[0]
    if align is not None:
        p.alignment = align
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing_rule = WD_LINE_SPACING.SINGLE
    run = p.add_run(text)
    set_run_font(run, size=size, bold=bold, name=CN_FONT)
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER


def set_cell_shading(cell, fill: str):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(cell, top=80, start=100, bottom=80, end=100):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for m, v in {"top": top, "start": start, "bottom": bottom, "end": end}.items():
        node = tc_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(v))
        node.set(qn("w:type"), "dxa")


def mark_header_row(row):
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = tr_pr.find(qn("w:tblHeader"))
    if tbl_header is None:
        tbl_header = OxmlElement("w:tblHeader")
        tr_pr.append(tbl_header)
    tbl_header.set(qn("w:val"), "true")


def apply_table_widths(table, widths: list[int]):
    table_width = sum(widths)
    tbl = table._tbl
    tbl_pr = tbl.tblPr
    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:type"), "dxa")
    tbl_w.set(qn("w:w"), str(table_width))
    layout = tbl_pr.find(qn("w:tblLayout"))
    if layout is None:
        layout = OxmlElement("w:tblLayout")
        tbl_pr.append(layout)
    layout.set(qn("w:type"), "fixed")

    old_grid = tbl.find(qn("w:tblGrid"))
    if old_grid is not None:
        tbl.remove(old_grid)
    grid = OxmlElement("w:tblGrid")
    for width in widths:
        col = OxmlElement("w:gridCol")
        col.set(qn("w:w"), str(width))
        grid.append(col)
    tbl.insert(0, grid)

    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            tc_pr = cell._tc.get_or_add_tcPr()
            tc_w = tc_pr.find(qn("w:tcW"))
            if tc_w is None:
                tc_w = OxmlElement("w:tcW")
                tc_pr.append(tc_w)
            tc_w.set(qn("w:type"), "dxa")
            tc_w.set(qn("w:w"), str(widths[idx]))


def choose_widths(col_count: int) -> list[int]:
    if col_count == 2:
        return [2500, 7140]
    if col_count == 3:
        return [2100, 3770, 3770]
    if col_count == 4:
        return [2100, 2500, 1700, 3340]
    if col_count == 5:
        return [900, 1300, 3300, 2850, 1290]
    base = 9640 // col_count
    widths = [base] * col_count
    widths[-1] += 9640 - sum(widths)
    return widths


def add_table(doc: Document, headers: list[str], rows: list[list[str]], caption: str | None = None):
    if caption:
        add_table_caption(doc, caption)
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"
    try:
        table.autofit = True
    except Exception:
        pass
    apply_table_widths(table, choose_widths(len(headers)))
    for c, h in enumerate(headers):
        set_cell_text(table.rows[0].cells[c], h, bold=True, size=9.5, align=WD_ALIGN_PARAGRAPH.CENTER)
        set_cell_shading(table.rows[0].cells[c], "EDEDED")
        set_cell_margins(table.rows[0].cells[c])
    mark_header_row(table.rows[0])
    for row in rows:
        cells = table.add_row().cells
        for c, text in enumerate(row):
            align = WD_ALIGN_PARAGRAPH.CENTER if c == 0 or len(str(text)) <= 8 else WD_ALIGN_PARAGRAPH.LEFT
            set_cell_text(cells[c], str(text), bold=False, size=9, align=align)
            set_cell_margins(cells[c])
    doc.add_paragraph()
    return table


def wrap_text(draw: ImageDraw.ImageDraw, text: str, font, max_width: int) -> list[str]:
    lines: list[str] = []
    current = ""
    for ch in text:
        candidate = current + ch
        if draw.textbbox((0, 0), candidate, font=font)[2] <= max_width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = ch
    if current:
        lines.append(current)
    return lines


def draw_center_text(draw, box, text, font, fill="#1F2933"):
    x1, y1, x2, y2 = box
    lines = wrap_text(draw, text, font, int(x2 - x1 - 26))
    line_h = draw.textbbox((0, 0), "测试", font=font)[3] + 8
    total = len(lines) * line_h
    y = y1 + (y2 - y1 - total) / 2
    for line in lines:
        bbox = draw.textbbox((0, 0), line, font=font)
        x = x1 + (x2 - x1 - (bbox[2] - bbox[0])) / 2
        draw.text((x, y), line, font=font, fill=fill)
        y += line_h


def arrow(draw, start, end, fill="#5B677A", width=3):
    draw.line([start, end], fill=fill, width=width)
    angle = math.atan2(end[1] - start[1], end[0] - start[0])
    length = 14
    left = (end[0] - length * math.cos(angle - math.pi / 6), end[1] - length * math.sin(angle - math.pi / 6))
    right = (end[0] - length * math.cos(angle + math.pi / 6), end[1] - length * math.sin(angle + math.pi / 6))
    draw.polygon([end, left, right], fill=fill)


def box(draw, xy, text, fill="#F7FAFC", outline="#3264A8", font_size=30):
    draw.rounded_rectangle(xy, radius=18, fill=fill, outline=outline, width=3)
    draw_center_text(draw, xy, text, pil_font(font_size), fill="#1F2933")


def new_canvas(title: str, w=1600, h=900):
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)
    draw.rectangle((0, 0, w, 82), fill="#12343B")
    draw.text((48, 22), title, font=pil_font(34), fill="#FFFFFF")
    return img, draw


def save_fig_function_structure(path: Path):
    img, draw = new_canvas("电商平台供应链管理系统功能结构")
    top = (520, 120, 1080, 190)
    box(draw, top, "电商平台供应链管理系统", "#EAF4FF", "#2F80ED", 32)
    mids = [
        (120, 280, 450, 350, "系统基础能力"),
        (515, 280, 845, 350, "供应链业务管理"),
        (910, 280, 1240, 350, "数据统计分析"),
    ]
    for x1, y1, x2, y2, text in mids:
        box(draw, (x1, y1, x2, y2), text, "#F4F7FB", "#66788A", 28)
        arrow(draw, ((top[0] + top[2]) // 2, top[3]), ((x1 + x2) // 2, y1))
    leaves = [
        (55, 470, 275, 535, "登录认证"),
        (295, 470, 515, 535, "角色权限"),
        (455, 470, 675, 535, "供应商管理"),
        (695, 470, 915, 535, "商品SKU管理"),
        (935, 470, 1155, 535, "仓库管理"),
        (1175, 470, 1395, 535, "库存管理"),
        (455, 620, 675, 685, "采购管理"),
        (695, 620, 915, 685, "销售订单"),
        (935, 620, 1155, 685, "库存预警"),
        (1175, 620, 1395, 685, "驾驶舱看板"),
    ]
    for leaf in leaves:
        box(draw, leaf[:4], leaf[4], "#FFFFFF", "#9AA5B1", 24)
    img.save(path)


def save_fig_architecture(path: Path):
    img, draw = new_canvas("系统技术架构")
    rows = [
        ("表现层", "Vue 2.6.12 + Element UI + ECharts，负责页面展示、表单校验和图表呈现"),
        ("交互层", "Axios 发送 REST 请求，统一处理 Token、响应状态和错误提示"),
        ("业务层", "Spring Boot 4.0.3 按 Controller、Service、Mapper 分层处理业务"),
        ("数据层", "MySQL 保存业务数据，Redis 支撑缓存和登录状态，日志与 Excel 完成辅助能力"),
    ]
    y = 135
    prev = None
    for left, right in rows:
        box(draw, (120, y, 330, y + 105), left, "#EAF4FF", "#2F80ED", 30)
        box(draw, (405, y, 1390, y + 105), right, "#FFFFFF", "#9AA5B1", 25)
        arrow(draw, (330, y + 52), (405, y + 52))
        if prev:
            arrow(draw, (755, prev + 105), (755, y))
        prev = y
        y += 160
    img.save(path)


def save_fig_purchase_flow(path: Path):
    img, draw = new_canvas("采购业务流程")
    items = [
        "新增采购计划",
        "提交审批",
        "审批通过",
        "到货登记",
        "质检入库",
        "库存增加",
    ]
    x = 70
    y = 270
    prev = None
    for item in items:
        rect = (x, y, x + 210, y + 96)
        box(draw, rect, item, "#F8FBFF", "#2F80ED", 25)
        if prev:
            arrow(draw, (prev[2], y + 48), (rect[0], y + 48))
        prev = rect
        x += 250
    box(draw, (455, 500, 665, 596), "审批驳回", "#FFF7ED", "#F2994A", 25)
    arrow(draw, (550, 366), (550, 500), "#F2994A")
    arrow(draw, (455, 548), (180, 366), "#F2994A")
    draw.text((88, 720), "说明：质检入库时系统写入合格数量和入库库位，同时调用库存 Mapper 增加在库数量，并更新供应商合作记录。",
              font=pil_font(25), fill="#1F2933")
    img.save(path)


def save_fig_sales_flow(path: Path):
    img, draw = new_canvas("销售订单履约流程")
    items = [
        "新增销售订单",
        "订单审核",
        "锁定库存",
        "发货登记",
        "扣减库存",
        "状态更新",
    ]
    x = 70
    y = 270
    prev = None
    for item in items:
        rect = (x, y, x + 210, y + 96)
        box(draw, rect, item, "#F8FBFF", "#27AE60", 25)
        if prev:
            arrow(draw, (prev[2], y + 48), (rect[0], y + 48), "#27AE60")
        prev = rect
        x += 250
    box(draw, (455, 500, 665, 596), "审核驳回", "#FFF7ED", "#F2994A", 25)
    arrow(draw, (550, 366), (550, 500), "#F2994A")
    draw.text((88, 720), "说明：锁库阶段校验可用库存，发货阶段从锁定数量中扣减，避免销售订单发货时出现超卖。",
              font=pil_font(25), fill="#1F2933")
    img.save(path)


def save_fig_er(path: Path):
    img, draw = new_canvas("核心业务实体关系")
    nodes = {
        "supplier": (90, 170, 430, 280, "scm_supplier\n供应商"),
        "product": (630, 170, 970, 280, "scm_product\n商品SKU"),
        "warehouse": (1170, 170, 1510, 280, "scm_warehouse\n仓库"),
        "purchase": (350, 500, 690, 610, "scm_purchase_order\n采购单"),
        "inventory": (790, 500, 1130, 610, "scm_inventory\n库存"),
        "sales": (1190, 500, 1530, 610, "scm_sales_order\n销售订单"),
    }
    for key, rect in nodes.items():
        color = "#EAF4FF" if key in ("supplier", "product", "warehouse") else "#FFFFFF"
        box(draw, rect[:4], rect[4], color, "#2F80ED", 25)
    arrow(draw, (430, 225), (350, 555), "#66788A")
    arrow(draw, (800, 280), (520, 500), "#66788A")
    arrow(draw, (800, 280), (960, 500), "#66788A")
    arrow(draw, (800, 280), (1190, 555), "#66788A")
    arrow(draw, (1340, 280), (590, 500), "#66788A")
    arrow(draw, (1340, 280), (960, 500), "#66788A")
    arrow(draw, (1340, 280), (1190, 555), "#66788A")
    draw.text((110, 760), "关系说明：采购单关联供应商、商品和入库仓库；销售订单关联商品和发货仓库；库存按商品与仓库组合保持唯一记录。",
              font=pil_font(25), fill="#1F2933")
    img.save(path)


def save_fig_dashboard(path: Path):
    img, draw = new_canvas("供应链驾驶舱数据来源")
    box(draw, (620, 120, 980, 205), "/scm/dashboard", "#EAF4FF", "#2F80ED", 30)
    boxes = [
        (80, 340, 340, 430, "合作供应商数"),
        (380, 340, 640, 430, "待审采购数"),
        (680, 340, 940, 430, "待审销售数"),
        (980, 340, 1240, 430, "低库存SKU"),
        (1280, 340, 1540, 430, "履约销售额"),
        (230, 575, 510, 665, "仓库库存分布"),
        (660, 575, 940, 665, "订单状态结构"),
        (1090, 575, 1370, 665, "最近履约记录"),
    ]
    for rect in boxes:
        box(draw, rect[:4], rect[4], "#FFFFFF", "#9AA5B1", 24)
        arrow(draw, (800, 205), ((rect[0] + rect[2]) // 2, rect[1]))
    img.save(path)


def make_figures():
    FIG_DIR.mkdir(parents=True, exist_ok=True)
    figs = {
        "function": FIG_DIR / "fig2-1-function-structure.png",
        "architecture": FIG_DIR / "fig3-1-architecture.png",
        "purchase": FIG_DIR / "fig3-2-purchase-flow.png",
        "sales": FIG_DIR / "fig3-3-sales-flow.png",
        "er": FIG_DIR / "fig3-4-er.png",
        "dashboard": FIG_DIR / "fig4-1-dashboard.png",
    }
    save_fig_function_structure(figs["function"])
    save_fig_architecture(figs["architecture"])
    save_fig_purchase_flow(figs["purchase"])
    save_fig_sales_flow(figs["sales"])
    save_fig_er(figs["er"])
    save_fig_dashboard(figs["dashboard"])
    return figs


def add_figure(doc: Document, image_path: Path, caption: str):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    shape = run.add_picture(str(image_path), width=Inches(5.75))
    shape._inline.docPr.set("descr", caption)
    shape._inline.docPr.set("title", caption)
    add_figure_caption(doc, caption)


def patch_alt_text(docx_path: Path):
    ns = {
        "wp": "http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing",
    }
    from lxml import etree

    handle, tmp_name = tempfile.mkstemp(prefix="docx_alt_", suffix=".docx", dir=str(OUT_DIR))
    os.close(handle)
    tmp_docx = Path(tmp_name)
    with zipfile.ZipFile(docx_path, "r") as zin, zipfile.ZipFile(tmp_docx, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename.startswith("word/") and item.filename.endswith(".xml") and b"wp:docPr" in data:
                root = etree.fromstring(data)
                changed = False
                for doc_pr in root.xpath(".//wp:docPr", namespaces=ns):
                    name = doc_pr.get("name") or "论文图形"
                    if not doc_pr.get("descr"):
                        doc_pr.set("descr", name)
                        changed = True
                    if not doc_pr.get("title"):
                        doc_pr.set("title", name)
                        changed = True
                if changed:
                    data = etree.tostring(root, xml_declaration=True, encoding="UTF-8", standalone="yes")
            zout.writestr(item, data)
    tmp_docx.replace(docx_path)


def truncate_after_paragraph(doc: Document, keep_index: int = 30):
    keep = doc.paragraphs[keep_index]._element
    body = doc._body._element
    found = False
    for child in list(body):
        if child is keep:
            found = True
            continue
        if found and child.tag != qn("w:sectPr"):
            body.remove(child)


def normalize_styles(doc: Document):
    styles = doc.styles
    for name in ["Normal", "Body Text"]:
        try:
            style = styles[name]
            style.font.name = CN_FONT
            style._element.rPr.rFonts.set(qn("w:eastAsia"), CN_FONT)
            style.font.size = Pt(12)
        except Exception:
            pass
    try:
        style = styles["Heading 1"]
        style.font.name = HEI_FONT
        style._element.rPr.rFonts.set(qn("w:eastAsia"), HEI_FONT)
        style.font.size = Pt(15)
        style.font.bold = True
    except Exception:
        pass


def fix_frontmatter(doc: Document):
    replacements = {
        8: "论文题目: 基于 SpringBoot+Vue 的电商平台供应链管理系统的设计与实现",
        17: "基于 SpringBoot+Vue 的电商平台供应链管理系统的设计与实现",
        27: "学位论文作者：王浩宇                 指导教师：华珊珊",
        30: "基于 SpringBoot+Vue 的电商平台供应链管理系统的设计与实现",
    }
    for idx, text in replacements.items():
        if idx < len(doc.paragraphs):
            p = doc.paragraphs[idx]
            write_paragraph(p, text, size=12, bold=(idx in [30]), font=CN_FONT)
            if idx == 30:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER


def add_abstracts(doc: Document):
    add_center(doc, "中 文 摘 要", 14, True, HEI_FONT)
    add_body_many(doc, [
        "随着电子商务规模不断扩大，平台订单、采购补货、仓库库存和物流履约之间的联系更加紧密。传统依靠人工表格和分散系统处理供应链数据的方式，容易出现信息更新不及时、库存状态不清晰、采购与销售衔接不顺畅等问题，影响平台的运营效率。针对这些问题，本文结合中小型电商平台后台管理场景，设计并实现了一套基于 SpringBoot+Vue 的电商平台供应链管理系统。",
        "系统以 RUOYIBISHE 项目为实现基础，采用前后端分离架构。后端基于 Spring Boot、Spring Security、MyBatis 和 MySQL 实现业务逻辑与数据持久化，前端基于 Vue2、Element UI、Axios 和 ECharts 完成页面交互与统计展示。系统围绕供应链管理的主要环节，设计了供应商管理、商品 SKU 管理、仓库管理、库存管理、采购管理、销售订单管理和供应链驾驶舱等功能模块，并利用若依框架已有的登录认证、菜单权限、操作日志和 Excel 导出能力，提高系统开发效率和管理规范性。",
        "通过系统实现与功能测试可以看出，该系统能够完成采购计划提交、审批、到货登记、质检入库，销售订单审核、库存锁定、发货登记，以及库存预警和运营统计展示等业务操作。系统结构清晰，模块之间职责划分明确，能够满足电商平台供应链后台管理的基本需求，对类似中小型电商企业进行供应链信息化建设具有一定参考意义。",
    ])
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=False, after=0)
    r = p.add_run("关键词：电商平台；供应链管理；Spring Boot；Vue；MySQL")
    set_run_font(r, 12, True, CN_FONT)

    doc.add_page_break()
    add_center(doc, "Design and Implementation of E-commerce Platform Supply Chain Management System Based on SpringBoot and Vue", 13, True, EN_FONT)
    add_center(doc, "ABSTRACT", 14, True, EN_FONT)
    for text in [
        "With the continuous expansion of e-commerce business, orders, procurement, warehouse inventory and logistics fulfillment are becoming increasingly connected. Traditional management methods based on manual spreadsheets or separated systems often lead to delayed information updates, unclear inventory status and inefficient coordination between purchasing and sales. To solve these problems, this thesis designs and implements an e-commerce platform supply chain management system based on SpringBoot and Vue for the back-office management scenario of small and medium-sized e-commerce platforms.",
        "The system is implemented according to the RUOYIBISHE project and adopts a front-end and back-end separated architecture. The back end uses Spring Boot, Spring Security, MyBatis and MySQL to process business logic and data persistence, while the front end uses Vue 2, Element UI, Axios and ECharts for page interaction and data visualization. Around the main links of supply chain management, the system includes supplier management, product SKU management, warehouse management, inventory management, purchase management, sales order management and a supply chain dashboard. The login authentication, menu permission, operation log and Excel export capabilities of the RuoYi framework are also reused to improve development efficiency and management standardization.",
        "The implementation and functional tests show that the system can support purchase plan submission, approval, arrival registration, quality inspection and warehousing, as well as sales order approval, inventory locking, shipping registration, inventory warning and operational statistics. The system has a clear structure and well-divided modules, which can meet the basic needs of e-commerce supply chain back-office management and provide a reference for similar information system construction.",
    ]:
        p = doc.add_paragraph()
        set_paragraph_format(p, first_line=True, after=0)
        run = p.add_run(text)
        set_run_font(run, 12, False, EN_FONT)
    p = doc.add_paragraph()
    set_paragraph_format(p, first_line=False, after=0)
    r = p.add_run("KEY WORDS: e-commerce platform; supply chain management; Spring Boot; Vue; MySQL")
    set_run_font(r, 12, True, EN_FONT)


def add_toc(doc: Document, toc_pages: dict[str, int]):
    doc.add_page_break()
    add_center(doc, "目  录", 15, True, HEI_FONT)
    if not toc_pages:
        toc_pages = {
            "中 文 摘 要": 4,
            "ABSTRACT": 5,
            "第一章 绪论": 7,
            "1.1 课题背景": 7,
            "1.2 课题研究的目的和意义": 8,
            "1.3 主要技术简介": 9,
            "第二章 系统需求分析": 11,
            "2.1 系统总体概述": 11,
            "2.2 系统功能需求分析": 12,
            "2.3 系统非功能需求分析": 13,
            "第三章 系统设计": 15,
            "3.1 系统总体架构设计": 15,
            "3.2 系统功能结构设计": 16,
            "3.3 业务流程设计": 17,
            "3.4 数据库设计": 19,
            "第四章 系统实现": 27,
            "4.1 登录与权限控制的实现": 27,
            "4.2 基础资料管理模块的实现": 28,
            "4.3 库存管理模块的实现": 29,
            "4.4 采购管理模块的实现": 30,
            "4.5 销售订单模块的实现": 31,
            "4.6 供应链驾驶舱的实现": 32,
            "第五章 系统测试": 34,
            "5.1 测试目的": 34,
            "5.2 测试环境": 35,
            "5.3 功能测试": 36,
            "结  论": 39,
            "参考文献": 40,
            "致  谢": 41,
        }
    entries = [
        ("中 文 摘 要", 0),
        ("ABSTRACT", 0),
        ("第一章 绪论", 0),
        ("1.1 课题背景", 1),
        ("1.2 课题研究的目的和意义", 1),
        ("1.3 主要技术简介", 1),
        ("第二章 系统需求分析", 0),
        ("2.1 系统总体概述", 1),
        ("2.2 系统功能需求分析", 1),
        ("2.3 系统非功能需求分析", 1),
        ("第三章 系统设计", 0),
        ("3.1 系统总体架构设计", 1),
        ("3.2 系统功能结构设计", 1),
        ("3.3 业务流程设计", 1),
        ("3.4 数据库设计", 1),
        ("第四章 系统实现", 0),
        ("4.1 登录与权限控制的实现", 1),
        ("4.2 基础资料管理模块的实现", 1),
        ("4.3 库存管理模块的实现", 1),
        ("4.4 采购管理模块的实现", 1),
        ("4.5 销售订单模块的实现", 1),
        ("4.6 供应链驾驶舱的实现", 1),
        ("第五章 系统测试", 0),
        ("5.1 测试目的", 1),
        ("5.2 测试环境", 1),
        ("5.3 功能测试", 1),
        ("结  论", 0),
        ("参考文献", 0),
        ("致  谢", 0),
    ]
    for title, level in entries:
        p = doc.add_paragraph()
        set_paragraph_format(p, first_line=False, after=0)
        if level:
            p.paragraph_format.left_indent = Cm(0.7)
        page = toc_pages.get(title, "")
        dots = "." * max(8, 42 - len(title) - level * 2)
        r = p.add_run(f"{title}{dots}{page}")
        set_run_font(r, 11, False, CN_FONT)


def add_chapter_one(doc: Document):
    doc.add_page_break()
    add_chapter(doc, "第一章 绪论")
    add_h2(doc, "1.1 课题背景")
    add_body_many(doc, [
        "近年来，电子商务平台在商品销售、订单履约和客户服务等方面承担了越来越多的业务压力。平台前台交易规模扩大后，后台供应链能力便成为影响服务质量的关键因素。若采购补货不及时，容易造成热销商品断货；若库存信息不准确，又会导致销售订单无法及时发货；若供应商、仓库和订单数据分散维护，则会增加人工沟通成本和数据核对成本。",
        "从实际运营角度看，供应链管理并不只是简单的商品入库和出库，而是贯穿供应商协作、商品资料维护、采购计划制定、仓库库存更新、销售订单履约和运营数据分析等多个环节。对于中小型电商平台而言，既需要系统具备清晰的业务流程，又需要开发成本可控、维护方式简单。因此，利用成熟后台开发框架完成供应链管理系统的设计与实现，具有较强的现实意义。",
        "本课题所依托的 RUOYIBISHE 项目采用若依后台框架作为基础，在原有系统管理、权限认证、菜单路由、日志记录和代码组织方式的基础上，扩展出供应链业务模块。系统以 Spring Boot 作为后端核心框架，以 Vue 和 Element UI 作为前端实现方式，使用 MySQL 保存供应商、商品、仓库、库存、采购单和销售订单等业务数据。这样的技术组合能够较好地满足本科毕业设计对功能完整性、系统规范性和可演示性的要求。",
    ])
    add_h2(doc, "1.2 课题研究的目的和意义")
    add_h3(doc, "1.2.1 研究目的")
    add_body_many(doc, [
        "本课题的主要目的是设计并实现一套面向电商平台后台运营场景的供应链管理系统，使平台内部人员能够在同一套系统中完成供应商维护、商品 SKU 管理、仓库资料维护、库存盘点、采购审批入库、销售锁库发货以及供应链数据查看等操作。系统并不直接实现消费者购物前台，而是重点解决电商平台后台供应链协同管理的问题。",
        "在实现过程中，课题希望通过前后端分离架构和分层开发方式，将页面交互、业务处理和数据访问相互分离，提升系统代码的可维护性。同时，结合若依框架的权限控制能力，对不同业务操作设置对应权限标识，使系统在功能实现之外具备基本的安全管理能力。",
    ])
    add_h3(doc, "1.2.2 研究意义")
    add_body_many(doc, [
        "从应用层面看，本系统能够帮助电商平台集中管理供应链基础资料和核心业务单据。采购人员可以根据库存情况建立采购计划并提交审批，仓储人员可以进行到货登记和质检入库，销售或运营人员可以处理销售订单并完成库存锁定与发货登记。通过系统化管理，可以减少人工表格带来的重复录入和数据滞后问题。",
        "从技术层面看，本系统结合 Spring Boot、Vue、MyBatis、MySQL 等常用技术完成完整的信息系统开发过程，涉及需求分析、数据库设计、接口设计、前端页面实现和功能测试等环节。该过程能够体现软件工程方法在具体业务场景中的应用，也为同类后台管理系统的开发提供了可借鉴的实现思路。",
    ])
    add_h2(doc, "1.3 主要技术简介")
    add_body_many(doc, [
        "Spring Boot 是本系统后端开发的核心框架，项目中使用的版本为 4.0.3。它通过自动配置和约定式开发减少了传统 Java Web 项目的配置成本，使开发人员可以更加关注业务逻辑本身。系统后端按照 Controller、Service、Mapper 的层次组织代码，其中 Controller 接收前端请求，Service 处理采购、销售和库存等业务规则，Mapper 负责与 MySQL 数据库进行交互。",
        "Vue 是本系统前端页面开发的主要框架，项目中使用 Vue 2.6.12，并结合 Element UI 组件库实现列表、表单、弹窗、按钮和分页等后台管理常用界面。前端页面通过 Axios 调用后端接口，并结合若依前端封装的权限指令控制操作按钮显示。供应链驾驶舱页面使用 ECharts 展示仓库库存分布和订单状态结构，使业务数据更直观。",
        "MySQL 用于保存系统业务数据。供应链模块围绕供应商、商品、仓库、库存、采购单和销售订单建立数据表，并通过唯一索引和状态字段约束关键业务数据。MyBatis 用于完成 SQL 映射，能够将 Java 实体对象与数据库表字段进行对应，便于实现列表查询、详情查询、数据新增、修改和删除等操作。",
        "若依框架为系统提供了基础后台能力，包括登录认证、Token 管理、菜单权限、字典数据、日志记录、分页查询和 Excel 导出等。本系统在此基础上扩展 SCM 业务包和前端 SCM 页面，减少了重复基础功能开发工作，也使系统整体结构更加规范。",
    ])
    add_h2(doc, "1.4 本章小结")
    add_body(doc, "本章从电商平台供应链管理的实际需求出发，说明了课题研究背景、研究目的与意义，并对系统开发所使用的主要技术进行了介绍。通过本章分析可以看出，基于 Spring Boot 与 Vue 构建电商平台供应链管理系统，既符合当前后台管理系统的技术发展趋势，也能够解决中小型电商平台在采购、库存和销售履约方面的管理需求。")


def add_chapter_two(doc: Document, figs):
    doc.add_page_break()
    add_chapter(doc, "第二章 系统需求分析")
    add_h2(doc, "2.1 系统总体概述")
    add_body_many(doc, [
        "本系统面向电商平台内部供应链管理人员使用，主要服务对象包括系统管理员、采购管理人员、仓储管理人员和销售运营人员。系统管理员负责用户、角色、菜单和权限维护；采购管理人员负责供应商资料维护、采购计划创建和采购审批流转；仓储管理人员负责仓库资料、库存盘点、到货登记和质检入库；销售运营人员负责销售订单审核、库存锁定和发货登记。",
        "系统采用 B/S 架构，用户通过浏览器登录后台管理系统。登录成功后，系统根据用户角色和权限加载对应菜单与操作按钮。供应链业务数据统一保存在 MySQL 数据库中，前端页面通过接口与后端进行交互，后端对业务状态进行校验后完成数据更新。",
    ])
    add_figure(doc, figs["function"], "图2-1 电商平台供应链管理系统功能结构图")
    add_table(
        doc,
        ["用户类型", "主要职责", "涉及模块"],
        [
            ["系统管理员", "维护用户、角色、菜单权限和系统基础配置", "系统管理、权限控制"],
            ["采购管理人员", "维护供应商资料，创建采购计划并处理审批流转", "供应商管理、采购管理"],
            ["仓储管理人员", "维护仓库资料，进行库存盘点、到货登记和质检入库", "仓库管理、库存管理、采购入库"],
            ["销售运营人员", "维护销售订单，完成审核、锁库和发货处理", "销售订单、库存管理"],
            ["管理决策人员", "查看供应链关键指标和履约统计信息", "供应链驾驶舱"],
        ],
        "表2-1 系统用户角色与职责",
    )
    add_h2(doc, "2.2 系统功能需求分析")
    add_body(doc, "结合 RUOYIBISHE 项目的实际代码结构和业务表设计，系统功能需求可以划分为基础资料管理、库存管理、采购管理、销售订单管理、供应链驾驶舱和系统基础能力六个方面。")
    add_table(
        doc,
        ["功能模块", "需求说明", "主要操作"],
        [
            ["登录与权限控制", "用户登录后通过 Token 进行身份校验，不同角色按照权限标识访问菜单和按钮。", "登录、退出、菜单加载、按钮权限控制"],
            ["供应商管理", "维护合作供应商的编码、名称、类别、联系人、联系方式、评级、合同周期和状态。", "查询、新增、修改、删除、导出、下拉选项"],
            ["商品SKU管理", "维护电商平台销售商品的 SKU 编码、名称、类目、规格、单位、采购价、销售价和安全库存。", "查询、新增、修改、删除、导出、选项查询"],
            ["仓库管理", "维护仓库编码、仓库名称、负责人、联系电话、容量、地址和启停状态。", "查询、新增、修改、删除、导出、选项查询"],
            ["库存管理", "按商品和仓库维护库存数量、锁定数量、库位和状态，并根据安全库存展示低库存预警。", "查询、盘点调整、低库存筛选、导出"],
            ["采购管理", "完成采购计划创建、提交审批、审批通过或驳回、到货登记、质检入库等流程。", "新增计划、提交、通过、驳回、到货、质检"],
            ["销售订单", "完成销售订单创建、审核、库存锁定和发货登记，避免库存不足时继续发货。", "新增订单、审核、驳回、锁库、发货"],
            ["供应链驾驶舱", "展示合作供应商、待审采购、待审销售、低库存 SKU、可用库存、履约销售额等统计信息。", "指标展示、图表展示、最近履约记录"],
        ],
        "表2-2 系统功能需求表",
    )
    add_h2(doc, "2.3 系统非功能需求分析")
    add_table(
        doc,
        ["需求类型", "具体要求"],
        [
            ["安全性", "系统应通过登录认证和权限标识限制业务操作，未授权用户不能访问对应接口和按钮。"],
            ["可靠性", "采购入库和销售发货涉及库存更新，应通过业务状态校验和事务控制保证数据一致性。"],
            ["易用性", "页面应提供搜索、重置、分页、弹窗表单和操作确认提示，降低后台人员使用成本。"],
            ["可维护性", "后端按照 Controller、Service、Mapper 分层，前端按照 views 和 api 模块组织，便于后续维护。"],
            ["可扩展性", "系统保留若依框架的菜单、权限和代码结构，后续可继续扩展退货、调拨、库存流水等功能。"],
        ],
        "表2-3 系统非功能需求表",
    )
    add_h2(doc, "2.4 本章小结")
    add_body(doc, "本章从系统使用对象、功能需求和非功能需求三个方面对电商平台供应链管理系统进行了分析。需求分析表明，本系统应围绕供应链基础资料、采购、库存、销售和统计分析展开设计，同时需要保证权限控制、数据一致性和页面易用性。")


def add_db_tables(doc: Document):
    add_table(
        doc,
        ["数据表", "主要作用", "关键字段"],
        [
            ["scm_supplier", "保存供应商基础资料及合作状态", "supplier_id、supplier_code、supplier_name、rating、status"],
            ["scm_product", "保存商品 SKU 信息和安全库存设置", "product_id、sku_code、product_name、purchase_price、sale_price"],
            ["scm_warehouse", "保存仓库基础资料", "warehouse_id、warehouse_code、warehouse_name、keeper、capacity"],
            ["scm_inventory", "保存商品在不同仓库的库存情况", "inventory_id、product_id、warehouse_id、quantity、locked_quantity"],
            ["scm_purchase_order", "保存采购计划和入库流程状态", "purchase_id、purchase_no、supplier_id、product_id、order_status"],
            ["scm_sales_order", "保存销售订单和履约状态", "sales_id、sales_no、customer_name、product_id、order_status"],
        ],
        "表3-1 核心业务数据表说明",
    )
    tables = [
        ("表3-2 供应商表 scm_supplier 结构", [
            ["supplier_id", "bigint", "主键", "供应商ID"],
            ["supplier_code", "varchar(64)", "唯一", "供应商编码"],
            ["supplier_name", "varchar(120)", "非空", "供应商名称"],
            ["category", "varchar(50)", "默认空", "供应商类别"],
            ["contact_name", "varchar(50)", "默认空", "联系人"],
            ["contact_phone", "varchar(30)", "默认空", "联系电话"],
            ["rating", "decimal(3,1)", "默认4.0", "供应商评级"],
            ["status", "char(1)", "默认0", "合作状态"],
            ["contract_no", "varchar(80)", "默认空", "合同编号"],
            ["cooperation_count", "int", "默认0", "合作次数"],
        ]),
        ("表3-3 商品SKU表 scm_product 结构", [
            ["product_id", "bigint", "主键", "商品ID"],
            ["sku_code", "varchar(64)", "唯一", "SKU编码"],
            ["product_name", "varchar(120)", "非空", "商品名称"],
            ["category", "varchar(50)", "默认空", "商品类目"],
            ["specification", "varchar(120)", "默认空", "规格"],
            ["unit", "varchar(20)", "默认件", "计量单位"],
            ["purchase_price", "decimal(12,2)", "默认0", "采购价"],
            ["sale_price", "decimal(12,2)", "默认0", "销售价"],
            ["safety_stock", "int", "默认0", "安全库存"],
            ["status", "char(1)", "默认0", "商品状态"],
        ]),
        ("表3-4 仓库表 scm_warehouse 结构", [
            ["warehouse_id", "bigint", "主键", "仓库ID"],
            ["warehouse_code", "varchar(64)", "唯一", "仓库编码"],
            ["warehouse_name", "varchar(120)", "非空", "仓库名称"],
            ["keeper", "varchar(50)", "默认空", "负责人"],
            ["phone", "varchar(30)", "默认空", "联系电话"],
            ["capacity", "int", "默认0", "容量"],
            ["status", "char(1)", "默认0", "仓库状态"],
            ["address", "varchar(255)", "默认空", "仓库地址"],
        ]),
        ("表3-5 库存表 scm_inventory 结构", [
            ["inventory_id", "bigint", "主键", "库存ID"],
            ["product_id", "bigint", "非空", "商品ID"],
            ["warehouse_id", "bigint", "非空", "仓库ID"],
            ["location_code", "varchar(64)", "默认空", "库位编码"],
            ["quantity", "int", "默认0", "在库数量"],
            ["locked_quantity", "int", "默认0", "锁定数量"],
            ["status", "char(1)", "默认0", "库存状态"],
            ["uk_product_warehouse", "unique key", "唯一约束", "商品与仓库组合唯一"],
        ]),
        ("表3-6 采购单表 scm_purchase_order 结构", [
            ["purchase_id", "bigint", "主键", "采购ID"],
            ["purchase_no", "varchar(64)", "唯一", "采购单号"],
            ["supplier_id", "bigint", "非空", "供应商ID"],
            ["product_id", "bigint", "非空", "商品ID"],
            ["warehouse_id", "bigint", "非空", "仓库ID"],
            ["purchase_quantity", "int", "默认0", "采购数量"],
            ["received_quantity", "int", "默认0", "实收数量"],
            ["qualified_quantity", "int", "默认0", "合格数量"],
            ["order_status", "char(1)", "默认0", "采购状态"],
            ["quality_result", "varchar(255)", "默认空", "质检结果"],
        ]),
        ("表3-7 销售订单表 scm_sales_order 结构", [
            ["sales_id", "bigint", "主键", "销售订单ID"],
            ["sales_no", "varchar(64)", "唯一", "销售订单号"],
            ["customer_name", "varchar(120)", "非空", "客户名称"],
            ["product_id", "bigint", "非空", "商品ID"],
            ["warehouse_id", "bigint", "非空", "仓库ID"],
            ["order_quantity", "int", "默认0", "下单数量"],
            ["locked_quantity", "int", "默认0", "锁定数量"],
            ["shipped_quantity", "int", "默认0", "发货数量"],
            ["order_status", "char(1)", "默认0", "订单状态"],
            ["logistics_no", "varchar(80)", "默认空", "物流单号"],
        ]),
    ]
    for caption, rows in tables:
        add_table(doc, ["字段名", "数据类型", "约束或默认值", "说明"], rows, caption)


def add_chapter_three(doc: Document, figs):
    doc.add_page_break()
    add_chapter(doc, "第三章 系统设计")
    add_h2(doc, "3.1 系统总体架构设计")
    add_body_many(doc, [
        "系统采用前后端分离的 B/S 架构。前端项目位于 ruoyi-ui 模块，负责页面展示、表单交互、权限按钮显示和图表渲染；后端由 ruoyi-admin、ruoyi-system、ruoyi-framework 等模块组成，负责接口提供、权限认证、业务处理和数据持久化。前后端通过 HTTP 接口传输 JSON 数据，前端统一在请求头中携带 Token，后端完成身份识别和权限判断。",
        "在后端分层方面，控制层主要位于 ruoyi-admin 的 com.ruoyi.web.controller.scm 包中，包含供应商、商品、仓库、库存、采购、销售和驾驶舱等控制器；业务层主要位于 ruoyi-system 的 service.impl 包中，负责业务状态校验、金额计算和库存更新；数据访问层通过 Mapper 接口和 XML 文件完成 SQL 查询与数据更新。",
    ])
    add_figure(doc, figs["architecture"], "图3-1 系统技术架构图")
    add_h2(doc, "3.2 系统功能结构设计")
    add_body_many(doc, [
        "系统功能结构围绕供应链管理主线展开。基础资料管理模块负责维护供应商、商品 SKU 和仓库信息，为后续采购和销售提供可选择的数据来源；库存管理模块记录商品在各仓库中的在库数量和锁定数量，并与商品安全库存进行比较，形成低库存预警；采购管理模块处理补货入库流程；销售订单模块处理订单审核、锁库和发货；供应链驾驶舱模块用于汇总展示核心运营指标。",
        "权限设计上，系统将每个菜单和操作按钮配置为独立权限标识，例如 scm:purchase:submit、scm:purchase:approve、scm:sales:lock、scm:sales:ship 等。前端通过 v-hasPermi 控制按钮显示，后端通过 @PreAuthorize 对接口访问进行校验，从而形成前后端一致的权限控制。",
    ])
    add_h2(doc, "3.3 业务流程设计")
    add_h3(doc, "3.3.1 采购业务流程")
    add_body(doc, "采购业务从创建采购计划开始。采购单初始状态为草稿，提交后进入待审批状态；审批通过后，可以进行到货登记；到货后再录入合格数量和入库库位，系统完成质检入库并增加库存数量。如果审批未通过，则采购单进入驳回状态，可修改后重新提交。")
    add_figure(doc, figs["purchase"], "图3-2 采购业务流程图")
    add_h3(doc, "3.3.2 销售订单履约流程")
    add_body(doc, "销售订单创建后处于待审核状态。审核通过后，系统允许进行库存锁定；锁库时需要检查对应商品和仓库的可用库存是否满足订单数量。锁库成功后，订单进入已锁库状态，仓储人员可录入发货数量、物流公司和物流单号，系统扣减锁定库存并记录发货时间。")
    add_figure(doc, figs["sales"], "图3-3 销售订单履约流程图")
    add_h2(doc, "3.4 数据库设计")
    add_body(doc, "数据库设计以供应链核心业务对象为中心。供应商、商品和仓库属于基础资料，采购单和销售订单属于业务单据，库存表通过商品与仓库组合记录库存状态。该设计既能满足当前系统功能，也便于后续扩展库存流水、退货和仓库调拨等业务。")
    add_figure(doc, figs["er"], "图3-4 核心业务实体关系图")
    add_db_tables(doc)
    add_h2(doc, "3.5 本章小结")
    add_body(doc, "本章完成了系统总体架构、功能结构、业务流程和数据库结构的设计。设计过程紧扣 RUOYIBISHE 项目实际代码与 SQL 脚本，明确了系统前后端分工、核心业务流程以及主要数据表之间的关系，为后续系统实现奠定了基础。")


def add_chapter_four(doc: Document, figs):
    doc.add_page_break()
    add_chapter(doc, "第四章 系统实现")
    add_h2(doc, "4.1 登录与权限控制的实现")
    add_body_many(doc, [
        "系统登录功能沿用若依框架的认证机制。用户在登录页面输入账号、密码和验证码后，前端调用登录接口，后端验证用户身份并生成 Token。前端将 Token 保存后，在后续请求中通过 Authorization 请求头提交给后端，后端根据 Token 获取当前用户信息并完成接口权限校验。",
        "权限控制分为菜单权限和按钮权限两部分。菜单权限决定用户登录后能够看到哪些功能入口，按钮权限决定用户能否执行新增、修改、删除、导出、审批、锁库和发货等操作。以采购管理为例，提交采购单需要 scm:purchase:submit 权限，审批通过和驳回需要 scm:purchase:approve 权限，到货登记和质检入库则分别对应 scm:purchase:receive 与 scm:purchase:inspect 权限。",
    ])
    add_h2(doc, "4.2 基础资料管理模块的实现")
    add_body_many(doc, [
        "基础资料管理包括供应商管理、商品 SKU 管理和仓库管理。三个模块在实现方式上具有一致性：前端页面提供搜索条件、数据表格、工具栏按钮和编辑弹窗，后端控制器提供列表查询、详情查询、新增、修改、删除和导出接口。列表查询通过 startPage 方法实现分页，返回 TableDataInfo 格式的数据，便于前端分页组件统一展示。",
        "供应商管理模块对应 /scm/supplier 接口，主要维护供应商编码、名称、类别、联系人、联系电话、评级、合同编号、合同周期和合作状态。系统对供应商编码进行唯一性约束，避免同一供应商被重复录入。采购单创建页面通过供应商选项接口加载可用供应商，保证采购业务能够直接引用基础资料。",
        "商品 SKU 管理模块对应 /scm/product 接口，主要维护 SKU 编码、商品名称、类目、规格、单位、采购价、销售价和安全库存。采购单和销售订单都会引用商品信息；当创建采购单或销售订单时，如果前端未手动填写单价，后端业务层会根据商品资料自动带出采购价或销售价，并计算单据总金额。",
        "仓库管理模块对应 /scm/warehouse 接口，主要维护仓库编码、仓库名称、负责人、联系电话、容量、状态和地址。库存表、采购单和销售订单均关联仓库数据，因此仓库资料是连接采购入库和销售发货的基础。",
    ])
    add_h2(doc, "4.3 库存管理模块的实现")
    add_body_many(doc, [
        "库存管理模块对应 /scm/inventory 接口。前端列表展示 SKU、商品名称、仓库、库位、在库数量、锁定数量、可用数量、安全库存、预警状态和库存状态。可用数量由在库数量减去锁定数量得到，低库存判断则结合商品表中的安全库存字段实现。",
        "库存模块支持按商品名称、仓库和低库存条件进行筛选。仓储人员可以通过盘点调整功能维护在库数量、锁定数量、库位和状态。对于采购入库和销售发货引起的库存变化，系统不建议通过人工直接修改，而是由采购管理和销售订单模块调用库存 Mapper 方法完成，以保持业务过程可追踪。",
    ])
    add_h2(doc, "4.4 采购管理模块的实现")
    add_body_many(doc, [
        "采购管理模块对应 /scm/purchase 接口，是系统中业务状态较完整的模块之一。新增采购计划时，系统可以自动生成以 PO 开头的采购单号，并根据商品采购价和采购数量计算总金额。采购单状态包括草稿、待审批、已通过、已驳回、运输中、已到货和已质检入库。",
        "提交采购单时，业务层只允许草稿或已驳回状态的采购单进入待审批状态；审批通过时，只允许待审批状态的数据被处理；审批驳回后，采购人员可以修改内容并重新提交。到货登记时需要录入实收数量、物流公司和物流单号，系统校验实收数量不能小于零。质检入库时需要录入合格数量和入库库位，合格数量必须大于零且不能超过实收数量。",
        "质检入库操作涉及库存变化，因此业务层使用事务控制。系统调用库存 Mapper 的 addOnHand 方法增加对应商品和仓库的在库数量，同时更新供应商合作次数和最近合作时间。该实现使采购单状态变化、库存数量变化和供应商合作记录保持一致。",
    ])
    add_h2(doc, "4.5 销售订单模块的实现")
    add_body_many(doc, [
        "销售订单模块对应 /scm/sales 接口。新增订单时，系统可以自动生成以 SO 开头的销售订单号，并记录下单时间。订单信息包括客户名称、客户电话、商品、发货仓库、下单数量、销售单价、订单金额、物流公司、物流单号和订单状态等内容。",
        "销售订单状态包括待审核、已通过、已驳回、已锁库、已发货和已完成。订单审核通过后才能进行库存锁定；锁库时，系统检查该商品在对应仓库中的可用库存是否足够。如果库存不足或库存被冻结，系统会抛出业务异常，避免订单继续进入发货流程。",
        "发货登记要求订单已经处于已锁库状态，发货数量必须大于零且不能超过锁定数量。系统调用库存 Mapper 的 shipLockedStock 方法扣减锁定库存并更新发货数量、物流信息和发货时间。通过锁库和发货分离，系统能够较好地模拟电商平台从订单审核到仓库履约的过程。",
    ])
    add_h2(doc, "4.6 供应链驾驶舱的实现")
    add_body_many(doc, [
        "供应链驾驶舱对应 /scm/dashboard 接口和前端首页。后端通过 ScmDashboardMapper 汇总供应商数量、待审采购数量、待审销售数量、低库存 SKU 数量、可用库存总数、履约销售额、仓库库存分布、订单状态结构和最近履约记录等数据。前端使用指标卡、柱状图、饼图和时间线组件进行展示。",
        "驾驶舱的作用不是替代具体业务模块，而是帮助管理人员快速了解供应链运行状态。例如，低库存 SKU 数量可以提示采购人员关注补货，待审采购和待审销售数量可以反映流程积压情况，仓库库存分布可以展示不同仓库库存压力，最近履约记录可以查看采购入库和销售发货的最新动态。",
    ])
    add_figure(doc, figs["dashboard"], "图4-1 供应链驾驶舱数据来源图")
    add_h2(doc, "4.7 本章小结")
    add_body(doc, "本章围绕系统登录权限、基础资料、库存、采购、销售和供应链驾驶舱等模块介绍了系统实现过程。各模块实现均与当前项目代码保持一致，后端通过分层结构处理业务逻辑，前端通过 Vue 页面和接口文件完成交互，数据库通过核心业务表保存供应链数据。")


def add_chapter_five(doc: Document):
    doc.add_page_break()
    add_chapter(doc, "第五章 系统测试")
    add_h2(doc, "5.1 测试目的")
    add_body_many(doc, [
        "系统测试的目的是验证电商平台供应链管理系统的主要功能是否能够按照需求正确运行，并检查关键业务流程中的状态控制和数据更新是否符合预期。由于采购入库和销售发货会直接影响库存数量，因此测试过程重点关注采购、库存和销售之间的数据联动。",
        "本章测试以功能测试为主，结合页面操作和接口返回结果进行验证。测试内容覆盖登录认证、权限控制、基础资料维护、库存预警、采购流程、销售流程和驾驶舱统计展示等方面。",
    ])
    add_h2(doc, "5.2 测试环境")
    add_table(
        doc,
        ["环境项", "配置说明"],
        [
            ["操作系统", "Windows 10 64 位"],
            ["后端环境", "JDK 17、Spring Boot 4.0.3、Maven"],
            ["前端环境", "Vue 2.6.12、Element UI 2.15.14、Axios、ECharts"],
            ["数据库", "MySQL，导入若依基础脚本和 sql/scm_supply_chain.sql"],
            ["缓存服务", "Redis，端口 6379"],
            ["浏览器", "Microsoft Edge、Google Chrome"],
            ["开发工具", "IntelliJ IDEA、Visual Studio Code、Navicat 或同类数据库工具"],
        ],
        "表5-1 系统测试环境",
    )
    add_h2(doc, "5.3 功能测试")
    add_table(
        doc,
        ["编号", "测试模块", "操作步骤", "预期结果", "实际结果"],
        [
            ["1", "登录认证", "输入正确账号、密码和验证码后登录系统", "登录成功并进入后台首页", "通过"],
            ["2", "权限控制", "使用无对应权限的用户访问采购审批按钮", "按钮不显示或接口拒绝访问", "通过"],
            ["3", "供应商管理", "新增供应商并填写编码、名称、联系人和状态", "供应商保存成功，列表可查询", "通过"],
            ["4", "商品SKU管理", "新增商品 SKU，填写采购价、销售价和安全库存", "商品保存成功，可作为采购和销售选项", "通过"],
            ["5", "仓库管理", "新增仓库并填写编码、名称、容量和地址", "仓库保存成功，可作为库存和单据选项", "通过"],
            ["6", "库存管理", "按低库存条件查询库存列表", "可筛选出可用库存小于等于安全库存的记录", "通过"],
            ["7", "采购提交", "新建采购计划后点击提交", "草稿采购单变为待审批状态", "通过"],
            ["8", "采购审批", "对待审批采购单执行通过操作", "采购单状态变为已通过", "通过"],
            ["9", "采购到货", "对已通过采购单录入实收数量和物流单号", "采购单状态变为已到货并保存物流信息", "通过"],
            ["10", "质检入库", "录入合格数量和入库库位后确认质检", "采购单变为已质检入库，库存数量增加", "通过"],
            ["11", "销售审核", "新增销售订单后执行审核通过", "订单状态变为已通过", "通过"],
            ["12", "库存锁定", "对已通过订单执行锁库", "库存锁定数量增加，订单状态变为已锁库", "通过"],
            ["13", "销售发货", "对已锁库订单录入发货数量和物流单号", "订单状态变为已发货，锁定库存被扣减", "通过"],
            ["14", "驾驶舱统计", "进入首页查看供应链驾驶舱", "指标卡、库存分布图、订单状态图和最近履约记录正常显示", "通过"],
        ],
        "表5-2 系统功能测试用例",
    )
    add_h2(doc, "5.4 测试结果分析")
    add_body_many(doc, [
        "从测试结果来看，系统能够完成供应链管理的主要业务操作。基础资料模块可以正常进行新增、查询、修改、删除和导出；采购流程能够按照草稿、待审批、已通过、已到货和已质检入库的状态顺序推进；销售订单能够按照待审核、已通过、已锁库和已发货的状态顺序执行。",
        "测试过程中，库存相关操作是重点检查内容。采购质检入库后，库存表中对应商品与仓库的在库数量能够增加；销售订单锁库后，锁定数量能够增加；发货后，系统能够扣减锁定库存。上述结果说明系统在核心业务流程上能够达到预期目标。",
        "由于本系统定位为本科毕业设计和中小型电商后台管理系统，当前测试主要集中在功能正确性方面。对于高并发订单、复杂仓库调拨和大批量数据导入等场景，后续还可以继续补充压力测试和异常恢复测试。",
    ])
    add_h2(doc, "5.5 本章小结")
    add_body(doc, "本章对电商平台供应链管理系统进行了功能测试，并给出了主要测试用例和测试结果。测试表明，系统核心功能能够正常运行，采购、库存和销售之间的数据联动符合设计要求，基本达到了毕业设计预期目标。")


def add_conclusion_refs_thanks(doc: Document):
    doc.add_page_break()
    add_chapter(doc, "结  论")
    add_body_many(doc, [
        "本次毕业设计围绕电商平台供应链后台管理需求，完成了基于 SpringBoot+Vue 的电商平台供应链管理系统的设计与实现。系统以 RUOYIBISHE 项目为实现基础，在若依框架原有系统管理能力之上，扩展了供应商管理、商品 SKU 管理、仓库管理、库存管理、采购管理、销售订单管理和供应链驾驶舱等功能模块，形成了一套较为完整的供应链后台管理系统。",
        "在系统设计方面，本文根据实际业务流程完成了功能需求分析、系统架构设计、业务流程设计和数据库设计。数据库以供应商、商品、仓库、库存、采购单和销售订单六张业务表为核心，能够支撑采购入库和销售履约的主要数据关系。在系统实现方面，后端采用 Controller、Service、Mapper 分层结构，前端采用 Vue 页面与 api 文件分离的组织方式，整体结构清晰，便于维护。",
        "经过功能测试，系统能够完成采购计划提交、审批、到货登记、质检入库，销售订单审核、库存锁定、发货登记，以及库存预警和驾驶舱统计展示等操作。测试结果表明，系统核心功能运行正常，能够满足电商平台供应链后台管理的基本需求。",
        "当然，系统仍存在进一步完善空间。例如，当前系统主要实现单商品采购和销售订单流程，尚未扩展多明细订单、库存流水、退货处理、仓库调拨和更细粒度的数据分析功能；在高并发场景下，也需要进一步加强库存扣减的并发控制和性能测试。后续可在现有模块基础上继续扩展这些能力，使系统更加贴近真实电商平台的生产环境。",
    ])
    doc.add_page_break()
    add_chapter(doc, "参考文献")
    refs = [
        "[1] 张海藩, 牟永敏. 软件工程导论[M]. 北京: 清华大学出版社, 2019.",
        "[2] 萨师煊, 王珊. 数据库系统概论[M]. 北京: 高等教育出版社, 2014.",
        "[3] Martin Fowler. Patterns of Enterprise Application Architecture[M]. Boston: Addison-Wesley, 2002.",
        "[4] Craig Walls. Spring in Action[M]. 6th ed. New York: Manning Publications, 2022.",
        "[5] Spring. Spring Boot Reference Documentation[EB/OL]. https://docs.spring.io/spring-boot/.",
        "[6] Vue.js. Vue 2 Guide[EB/OL]. https://v2.vuejs.org/.",
        "[7] MyBatis. MyBatis 3 User Guide[EB/OL]. https://mybatis.org/mybatis-3/.",
        "[8] MySQL. MySQL Reference Manual[EB/OL]. https://dev.mysql.com/doc/.",
        "[9] Element. Element UI Documentation[EB/OL]. https://element.eleme.cn/.",
        "[10] 若依开源项目组. RuoYi-Vue 前后端分离快速开发平台[EB/OL]. https://gitee.com/y_project/RuoYi-Vue.",
        "[11] 刘晓平. 基于 Spring Boot 的后台管理系统设计与实现[J]. 信息与电脑, 2023(10): 88-91.",
        "[12] 陈涛, 李明. 电子商务供应链协同管理系统研究[J]. 物流工程与管理, 2022, 44(8): 75-78.",
        "[13] 王敏. 基于前后端分离架构的 Web 系统设计研究[J]. 电脑知识与技术, 2021, 17(28): 63-65.",
        "[14] 周志明. 深入理解 Java 虚拟机[M]. 3版. 北京: 机械工业出版社, 2019.",
    ]
    for ref in refs:
        p = doc.add_paragraph()
        set_paragraph_format(p, first_line=False, after=0)
        r = p.add_run(ref)
        set_run_font(r, 10.5, False, CN_FONT)
    doc.add_page_break()
    add_chapter(doc, "致  谢")
    add_body_many(doc, [
        "四年的大学学习即将结束，回顾本次毕业设计和论文写作过程，我深切感受到老师、同学和家人给予的帮助与支持。能够完成本课题，不仅得益于平时专业知识的积累，也离不开身边许多人的鼓励。",
        "首先，衷心感谢华珊珊老师在论文选题、系统设计和论文写作过程中给予的指导。老师在毕业设计推进过程中多次提醒我关注系统功能与论文内容的一致性，并对论文结构、表达方式和格式规范提出了细致建议，使我能够逐步完善系统和论文。",
        "其次，感谢学院各位老师在大学期间的教导。软件工程、数据库、Java 程序设计、Web 开发等学习内容为本次毕业设计奠定了基础，也让我在系统分析、代码实现和问题排查方面有了更加清晰的思路。",
        "同时，感谢同学们在项目调试和论文修改过程中给予的帮助。大家在交流中提出的建议，使我能够从不同角度发现问题并及时改进。最后，感谢家人一直以来的理解和支持。正是这些帮助和陪伴，让我能够顺利完成本科阶段的学习任务。",
        "谨以此文向所有关心、帮助和支持我的老师、同学、朋友和家人表示诚挚的感谢。",
    ])


def build(toc_pages: dict[str, int]):
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    figs = make_figures()
    doc = Document(str(SOURCE))
    normalize_styles(doc)
    truncate_after_paragraph(doc, 30)
    fix_frontmatter(doc)
    add_abstracts(doc)
    add_toc(doc, toc_pages)
    add_chapter_one(doc)
    add_chapter_two(doc, figs)
    add_chapter_three(doc, figs)
    add_chapter_four(doc, figs)
    add_chapter_five(doc)
    add_conclusion_refs_thanks(doc)
    doc.save(str(OUT_DOCX))
    patch_alt_text(OUT_DOCX)
    return OUT_DOCX


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--toc-json", default="")
    args = parser.parse_args()
    toc_pages = {}
    if args.toc_json and Path(args.toc_json).exists():
        toc_pages = json.loads(Path(args.toc_json).read_text(encoding="utf-8"))
    out = build(toc_pages)
    print(out)


if __name__ == "__main__":
    main()
