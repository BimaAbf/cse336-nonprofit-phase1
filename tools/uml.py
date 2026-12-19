"""Tiny UML class-diagram generator: one Python description -> PlantUML source + SVG.

PlantUML/Graphviz are not installed on this machine and online renderers are not allowed, so this
script draws the SVG itself from hand-placed boxes. The .puml files are produced from the same
description, so they can be rendered with PlantUML later and will show the same classes.
"""
from dataclasses import dataclass, field
from html import escape

CHAR_W = 7.4        # width of one 13 px Consolas character
LINE_H = 17
FONT = "Consolas, 'Courier New', monospace"


@dataclass
class Box:
    key: str
    name: str
    x: float
    y: float
    stereotype: str = ""
    attrs: list = field(default_factory=list)
    methods: list = field(default_factory=list)
    kind: str = "class"          # class, interface, abstract, package, note
    width: float | None = None
    fill: str = ""

    def __post_init__(self):
        lines = [self.name, f"«{self.stereotype}»" if self.stereotype else ""]
        lines += self.attrs + self.methods
        self.w = self.width or max(len(line) for line in lines) * CHAR_W + 24
        header = LINE_H * (2 if self.stereotype else 1) + 12
        self.header_h = header
        attrs_h = (len(self.attrs) * LINE_H + 8) if self.attrs or self.kind == "class" else 0
        methods_h = (len(self.methods) * LINE_H + 8) if self.methods else 0
        if self.kind in ("package", "note"):
            attrs_h, methods_h = len(self.attrs) * LINE_H + 10, 0
        self.attrs_h, self.methods_h = attrs_h, methods_h
        self.h = header + attrs_h + methods_h

    def side_point(self, side, t=0.5):
        if side == "top":
            return self.x + self.w * t, self.y
        if side == "bottom":
            return self.x + self.w * t, self.y + self.h
        if side == "left":
            return self.x, self.y + self.h * t
        return self.x + self.w, self.y + self.h * t


@dataclass
class Rel:
    src: str
    dst: str
    kind: str = "assoc"          # extends, implements, assoc, depends, composes, aggregates
    label: str = ""
    src_mult: str = ""
    dst_mult: str = ""
    src_side: str = ""
    dst_side: str = ""
    mid: float | None = None     # position of the middle segment (y for vertical, x for horizontal)
    src_t: float | None = None   # fixed anchor along the side (0..1); None = spread automatically
    dst_t: float | None = None

    def __post_init__(self):
        # Generalisation arrows share one triangle in the middle of the parent (UML tree style).
        if self.kind in ("extends", "implements") and self.dst_t is None:
            self.dst_t = 0.5


@dataclass
class Frame:
    """A package drawn as a labelled rectangle around some boxes (size worked out from the boxes)."""
    label: str
    keys: list
    fill: str = "#f6f9fb"
    pad: float = 16


def nbsp(text):
    """Escape for SVG and keep indentation (browsers trim leading spaces in SVG text)."""
    return escape(text).replace(" ", "\u00a0")


COLORS = {"class": "#ffffff", "interface": "#eaf4f2", "abstract": "#f3f6fa",
          "package": "#f7f8fa", "note": "#fffbea"}


class Diagram:
    def __init__(self, name, title, boxes, rels, width, height, frames=()):
        self.name, self.title = name, title
        self.boxes = {b.key: b for b in boxes}
        self.rels = rels
        self.frames = list(frames)
        # Grow the canvas if a box would be cut off at the right or bottom edge.
        self.width = max(width, int(max(b.x + b.w for b in boxes)) + 30)
        self.height = max(height, int(max(b.y + b.h for b in boxes)) + 30)

    # ------------------------------------------------------------------ geometry
    def _sides(self, rel):
        a, b = self.boxes[rel.src], self.boxes[rel.dst]
        if rel.src_side and rel.dst_side:
            return rel.src_side, rel.dst_side
        ax, ay = a.x + a.w / 2, a.y + a.h / 2
        bx, by = b.x + b.w / 2, b.y + b.h / 2
        vertical_gap = max(b.y - (a.y + a.h), a.y - (b.y + b.h))
        horizontal_gap = max(b.x - (a.x + a.w), a.x - (b.x + b.w))
        if vertical_gap > 0 and (vertical_gap >= horizontal_gap or horizontal_gap < 30):
            sides = ("bottom", "top") if by > ay else ("top", "bottom")
        else:
            sides = ("right", "left") if bx > ax else ("left", "right")
        return rel.src_side or sides[0], rel.dst_side or sides[1]

    def _anchors(self):
        """Spread several connections that touch the same side of a box."""
        slots = {}
        plan = []
        for rel in self.rels:
            s_side, d_side = self._sides(rel)
            plan.append((rel, s_side, d_side))
            if rel.src_t is None:
                slots.setdefault((rel.src, s_side), []).append((rel, "src"))
            if rel.dst_t is None:
                slots.setdefault((rel.dst, d_side), []).append((rel, "dst"))
        position = {}
        for rel in self.rels:
            if rel.src_t is not None:
                position[(id(rel), "src")] = rel.src_t
            if rel.dst_t is not None:
                position[(id(rel), "dst")] = rel.dst_t
        for (key, side), uses in slots.items():
            def other_coord(use):
                rel, end = use
                other = self.boxes[rel.dst if end == "src" else rel.src]
                centre = (other.x + other.w / 2) if side in ("top", "bottom") else (other.y + other.h / 2)
                return centre
            uses.sort(key=other_coord)
            for index, use in enumerate(uses):
                position[(id(use[0]), use[1])] = (index + 1) / (len(uses) + 1)
        return plan, position

    def _route(self, rel, s_side, d_side, position):
        a, b = self.boxes[rel.src], self.boxes[rel.dst]
        x1, y1 = a.side_point(s_side, position[(id(rel), "src")])
        x2, y2 = b.side_point(d_side, position[(id(rel), "dst")])
        if s_side in ("top", "bottom") and d_side in ("top", "bottom"):
            mid = rel.mid if rel.mid is not None else (y1 + y2) / 2
            if abs(x1 - x2) < 2:
                return [(x1, y1), (x2, y2)]
            return [(x1, y1), (x1, mid), (x2, mid), (x2, y2)]
        if s_side in ("left", "right") and d_side in ("left", "right"):
            mid = rel.mid if rel.mid is not None else (x1 + x2) / 2
            if abs(y1 - y2) < 2:
                return [(x1, y1), (x2, y2)]
            return [(x1, y1), (mid, y1), (mid, y2), (x2, y2)]
        if s_side in ("top", "bottom"):
            return [(x1, y1), (x1, y2), (x2, y2)]
        return [(x1, y1), (x2, y1), (x2, y2)]

    # ------------------------------------------------------------------ SVG
    def svg(self) -> str:
        out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.width}" height="{self.height}" '
               f'viewBox="0 0 {self.width} {self.height}" font-family="{FONT}" font-size="13" '
               f'xml:space="preserve" style="white-space:pre">',
               '<defs>'
               '<marker id="tri" viewBox="0 0 14 14" refX="13" refY="7" markerWidth="14" markerHeight="14" '
               'orient="auto-start-reverse" markerUnits="userSpaceOnUse"><path d="M1,1 L13,7 L1,13 z" '
               'fill="#fff" stroke="#333" stroke-width="1.3"/></marker>'
               '<marker id="arrow" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="12" markerHeight="12" '
               'orient="auto-start-reverse" markerUnits="userSpaceOnUse"><path d="M1,1 L11,6 L1,11" '
               'fill="none" stroke="#333" stroke-width="1.4"/></marker>'
               '<marker id="diamond" viewBox="0 0 18 10" refX="1" refY="5" markerWidth="18" markerHeight="10" '
               'orient="auto" markerUnits="userSpaceOnUse"><path d="M1,5 L9,1 L17,5 L9,9 z" '
               'fill="#333" stroke="#333"/></marker>'
               '<marker id="odiamond" viewBox="0 0 18 10" refX="1" refY="5" markerWidth="18" markerHeight="10" '
               'orient="auto" markerUnits="userSpaceOnUse"><path d="M1,5 L9,1 L17,5 L9,9 z" '
               'fill="#fff" stroke="#333"/></marker>'
               '</defs>',
               f'<rect width="{self.width}" height="{self.height}" fill="#ffffff"/>',
               f'<text x="20" y="30" font-size="18" font-weight="bold" fill="#0a4f48">{escape(self.title)}</text>']
        for frame in self.frames:
            out.append(self._frame_svg(frame))
        plan, position = self._anchors()
        labels = []
        for rel, s_side, d_side in plan:
            points = self._route(rel, s_side, d_side, position)
            path = " ".join(f"{'M' if i == 0 else 'L'}{x:.1f},{y:.1f}" for i, (x, y) in enumerate(points))
            dashed = rel.kind in ("implements", "depends")
            end = {"extends": "tri", "implements": "tri", "assoc": "arrow", "depends": "arrow",
                   "composes": "arrow", "aggregates": "arrow"}[rel.kind]
            start = {"composes": "diamond", "aggregates": "odiamond"}.get(rel.kind)
            dash_attr = ' stroke-dasharray="6,4"' if dashed else ""
            start_attr = f' marker-start="url(#{start})"' if start else ""
            out.append(f'<path d="{path}" fill="none" stroke="#333" stroke-width="1.3"'
                       f'{dash_attr} marker-end="url(#{end})"{start_attr}/>')
            if rel.label:
                (ax, ay), (bx, by) = self._label_segment(points)
                labels.append(((ax + bx) / 2, (ay + by) / 2, rel.label, "#0a4f48"))
            for mult, (px, py), (qx, qy) in ((rel.src_mult, points[0], points[1]),
                                              (rel.dst_mult, points[-1], points[-2])):
                if mult:
                    dx, dy = qx - px, qy - py
                    if abs(dx) > abs(dy):
                        labels.append((px + (14 if dx > 0 else -14), py - 7, mult, "#555"))
                    else:
                        labels.append((px + 12, py + (16 if dy > 0 else -8), mult, "#555"))
        for box in self.boxes.values():
            out.append(self._box_svg(box))
        for x, y, text, colour in labels:
            w = len(text) * CHAR_W * 0.92 + 8
            out.append(f'<rect x="{x - w / 2:.1f}" y="{y - 10:.1f}" width="{w:.1f}" height="16" '
                       f'fill="#ffffff" fill-opacity="0.92" rx="3"/>'
                       f'<text x="{x:.1f}" y="{y + 2:.1f}" text-anchor="middle" font-size="12" '
                       f'fill="{colour}">{escape(text)}</text>')
        out.append("</svg>")
        return "\n".join(out)

    def frame_bounds(self, frame):
        boxes = [self.boxes[k] for k in frame.keys]
        x1 = min(b.x for b in boxes) - frame.pad
        y1 = min(b.y for b in boxes) - frame.pad - 22
        x2 = max(b.x + b.w for b in boxes) + frame.pad
        y2 = max(b.y + b.h for b in boxes) + frame.pad
        return x1, y1, x2 - x1, y2 - y1

    def _frame_svg(self, frame):
        x, y, w, h = self.frame_bounds(frame)
        tab = len(frame.label) * CHAR_W + 20
        return (f'<rect x="{x:.1f}" y="{y:.1f}" width="{w:.1f}" height="{h:.1f}" fill="{frame.fill}" '
                f'stroke="#8fa3b3" stroke-width="1.2" rx="6"/>'
                f'<path d="M{x:.1f},{y + 22:.1f} L{x + tab:.1f},{y + 22:.1f} L{x + tab + 10:.1f},{y:.1f}" '
                f'fill="none" stroke="#8fa3b3" stroke-width="1.2"/>'
                f'<text x="{x + 10:.1f}" y="{y + 16:.1f}" font-weight="bold" fill="#0a4f48">'
                f'{escape(frame.label)}</text>')

    @staticmethod
    def _label_segment(points):
        if len(points) == 4:
            return points[1], points[2]
        if len(points) == 3:
            return points[0], points[1]
        return points[0], points[1]

    def _box_svg(self, b):
        fill = b.fill or COLORS[b.kind]
        dash = ' stroke-dasharray="5,3"' if b.kind == "note" else ""
        parts = [f'<rect x="{b.x}" y="{b.y}" width="{b.w:.1f}" height="{b.h}" fill="{fill}" '
                 f'stroke="#2d3a45" stroke-width="1.4" rx="4"{dash}/>']
        cx, y = b.x + b.w / 2, b.y + 18
        if b.stereotype:
            parts.append(f'<text x="{cx:.1f}" y="{y}" text-anchor="middle" font-size="12" '
                         f'fill="#5f6b7a">«{escape(b.stereotype)}»</text>')
            y += LINE_H
        style = ' font-style="italic"' if b.kind in ("interface", "abstract") else ""
        parts.append(f'<text x="{cx:.1f}" y="{y}" text-anchor="middle" font-weight="bold"{style}>'
                     f'{escape(b.name)}</text>')
        y = b.y + b.header_h
        if b.kind in ("package", "note"):
            parts.append(f'<line x1="{b.x}" y1="{y}" x2="{b.x + b.w:.1f}" y2="{y}" stroke="#2d3a45"/>')
            for i, line in enumerate(b.attrs):
                parts.append(f'<text x="{b.x + 10}" y="{y + 16 + i * LINE_H}">{nbsp(line)}</text>')
            return "\n".join(parts)
        if b.attrs_h:
            parts.append(f'<line x1="{b.x}" y1="{y}" x2="{b.x + b.w:.1f}" y2="{y}" stroke="#2d3a45"/>')
            for i, line in enumerate(b.attrs):
                parts.append(f'<text x="{b.x + 10}" y="{y + 16 + i * LINE_H}">{nbsp(line)}</text>')
            y += b.attrs_h
        if b.methods:
            parts.append(f'<line x1="{b.x}" y1="{y}" x2="{b.x + b.w:.1f}" y2="{y}" stroke="#2d3a45"/>')
            for i, line in enumerate(b.methods):
                parts.append(f'<text x="{b.x + 10}" y="{y + 16 + i * LINE_H}">{nbsp(line)}</text>')
        return "\n".join(parts)

    # ------------------------------------------------------------------ PlantUML
    def puml(self) -> str:
        lines = [f"@startuml {self.name}", f"title {self.title}", "skinparam classAttributeIconSize 0",
                 "hide empty members", ""]
        framed = {k: f for f in self.frames for k in f.keys}
        order = [b for f in self.frames for b in self.boxes.values() if b.key in f.keys]
        order += [b for b in self.boxes.values() if b.key not in framed]
        current = None
        for b in order:
            frame = framed.get(b.key)
            if frame is not current:
                if current is not None:
                    lines += ["}", ""]
                if frame is not None:
                    lines.append(f'package "{frame.label}" {{')
                current = frame
            if b.kind == "note":
                lines += [f'note as {b.key}', b.name, *b.attrs, "end note", ""]
                continue
            if b.kind == "package":
                lines.append(f'package "{b.name}" as {b.key} {{')
                lines += [f'  class "{item.strip()}" as {b.key}_{i}' for i, item in enumerate(b.attrs)]
                lines += ["}", ""]
                continue
            keyword = {"interface": "interface", "abstract": "abstract class"}.get(b.kind, "class")
            stereo = f" <<{b.stereotype}>>" if b.stereotype and b.kind == "class" else ""
            lines.append(f'{keyword} "{b.name}" as {b.key}{stereo} {{')
            lines += [f"  {a.replace('+ ', '+').replace('- ', '-').replace('# ', '#')}" for a in b.attrs]
            lines += [f"  {m.replace('+ ', '+').replace('- ', '-').replace('# ', '#')}" for m in b.methods]
            lines += ["}", ""]
        if current is not None:
            lines += ["}", ""]
        arrows = {"extends": "<|--", "implements": "<|..", "assoc": "-->", "depends": "..>",
                  "composes": "*-->", "aggregates": "o-->"}
        for r in self.rels:
            label = f" : {r.label}" if r.label else ""
            src_mult = f' "{r.src_mult}"' if r.src_mult else ""
            dst_mult = f' "{r.dst_mult}"' if r.dst_mult else ""
            if r.kind in ("extends", "implements"):
                lines.append(f"{r.dst} {arrows[r.kind]} {r.src}{label}")
            else:
                lines.append(f"{r.src}{src_mult} {arrows[r.kind]}{dst_mult} {r.dst}{label}")
        lines += ["", "@enduml", ""]
        return "\n".join(lines)
