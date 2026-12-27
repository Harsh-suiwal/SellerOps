// Draws a bar chart from the table next to it, so the numbers are also readable as text.
// <div class="chart" data-chart="columns" data-table="id-of-table"></div>
"use strict";

(function () {
  const SVG = "http://www.w3.org/2000/svg";
  const full = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 });
  const short = (value) => {
    if (value >= 100000) return "₹" + (value / 100000).toFixed(value % 100000 ? 1 : 0) + "L";
    if (value >= 1000) return "₹" + (value / 1000).toFixed(value % 1000 ? 1 : 0) + "K";
    return "₹" + Math.round(value);
  };

  const element = (name, attributes, parent) => {
    const node = document.createElementNS(SVG, name);
    Object.entries(attributes).forEach(([key, value]) => node.setAttribute(key, value));
    parent.append(node);
    return node;
  };
  const text = (parent, content, attributes) => {
    element("text", attributes, parent).textContent = content;
  };

  const readTable = (id) => [...document.querySelectorAll("#" + id + " tbody tr")].map((row) => ({
    label: row.cells[0].textContent.trim(),
    value: Number(row.cells[1].dataset.value),
  }));

  /** The next round number above the largest value, in four steps. */
  const niceStep = (max) => {
    const rough = max / 4 || 1;
    const power = 10 ** Math.floor(Math.log10(rough));
    return [1, 2, 2.5, 5, 10].map((factor) => factor * power).find((step) => step >= rough);
  };

  const showTooltip = (box, mark, point, x, y, scale) => {
    const tooltip = document.createElement("div");
    tooltip.className = "tooltip";
    const value = document.createElement("strong");
    value.textContent = full.format(point.value);
    tooltip.append(value, point.label);
    const hide = () => tooltip.remove();
    const show = () => {
      box.append(tooltip);
      const half = tooltip.offsetWidth / 2;
      tooltip.style.left = Math.min(Math.max(x * scale, half), box.clientWidth - half) + "px";
      tooltip.style.top = y * scale - 8 + "px";
    };
    mark.addEventListener("pointerenter", show);
    mark.addEventListener("pointerleave", hide);
    mark.addEventListener("focus", show);
    mark.addEventListener("blur", hide);
  };

  /** A bar with two rounded corners at its data end and a square baseline. */
  const columnPath = (x, y, width, height) => {
    const r = Math.min(4, height, width / 2);
    return `M${x},${y + height}V${y + r}Q${x},${y} ${x + r},${y}H${x + width - r}Q${x + width},${y} ${x + width},${y + r}V${y + height}Z`;
  };
  const barPath = (x, y, width, height) => {
    const r = Math.min(4, width, height / 2);
    return `M${x},${y}H${x + width - r}Q${x + width},${y} ${x + width},${y + r}V${y + height - r}Q${x + width},${y + height} ${x + width - r},${y + height}H${x}Z`;
  };

  const drawColumns = (box, points) => {
    const width = Math.max(box.clientWidth, 280);
    const height = 240;
    const left = 48;
    const bottom = height - 26;
    const top = 22;
    const step = niceStep(Math.max(...points.map((point) => point.value)));
    const max = step * 4;
    const yOf = (value) => bottom - (value / max) * (bottom - top);
    const svg = element("svg", { viewBox: `0 0 ${width} ${height}`, role: "group", "aria-label": box.dataset.label }, box);

    for (let i = 0; i <= 4; i++) {
      const y = yOf(step * i);
      element("line", { x1: left, x2: width, y1: y, y2: y, class: i ? "grid-line" : "base-line" }, svg);
      text(svg, short(step * i), { x: left - 8, y: y + 4, "text-anchor": "end" });
    }
    const slot = (width - left) / points.length;
    const barWidth = Math.min(24, Math.max(3, slot - 4));
    const labelEvery = Math.ceil(56 / slot);
    const best = points.reduce((a, b) => (b.value > a.value ? b : a));
    points.forEach((point, i) => {
      const x = left + slot * i + (slot - barWidth) / 2;
      const y = yOf(point.value);
      const mark = element("g", { class: "mark", tabindex: 0, role: "img", "aria-label": `${point.label}: ${full.format(point.value)}` }, svg);
      element("rect", { x: left + slot * i, y: top, width: slot, height: bottom - top, class: "hit" }, mark);
      if (point.value > 0) {
        element("path", { d: columnPath(x, y, barWidth, bottom - y), class: "bar" }, mark);
      }
      if ((points.length - 1 - i) % labelEvery === 0) {
        text(svg, point.label, { x: x + barWidth / 2, y: height - 6, "text-anchor": i === points.length - 1 ? "end" : "middle", dx: i === points.length - 1 ? barWidth / 2 : 0 });
      }
      if (point === best && point.value > 0) {
        text(svg, short(point.value), { x: x + barWidth / 2, y: y - 7, "text-anchor": "middle", class: "value" });
      }
      showTooltip(box, mark, point, x + barWidth / 2, y, box.clientWidth / width);
    });
  };

  const drawBars = (box, points) => {
    const width = Math.max(box.clientWidth, 240);
    const rowHeight = 52;
    const height = rowHeight * points.length + 4;
    const max = Math.max(...points.map((point) => point.value));
    const svg = element("svg", { viewBox: `0 0 ${width} ${height}`, role: "group", "aria-label": box.dataset.label }, box);
    points.forEach((point, i) => {
      const y = rowHeight * i;
      const length = Math.max(4, (point.value / max) * width);
      const mark = element("g", { class: "mark", tabindex: 0, role: "img", "aria-label": `${point.label}: ${full.format(point.value)}` }, svg);
      element("rect", { x: 0, y, width, height: rowHeight - 6, class: "hit" }, mark);
      text(mark, point.label, { x: 0, y: y + 15 });
      text(mark, full.format(point.value), { x: width, y: y + 15, "text-anchor": "end", class: "value" });
      element("path", { d: barPath(0, y + 24, length, 14), class: "bar" }, mark);
      showTooltip(box, mark, point, length / 2, y + 24, box.clientWidth / width);
    });
  };

  const draw = () => document.querySelectorAll("[data-chart]").forEach((box) => {
    box.replaceChildren();
    const points = readTable(box.dataset.table);
    if (points.some((point) => point.value > 0)) {
      (box.dataset.chart === "columns" ? drawColumns : drawBars)(box, points);
    }
  });

  draw();
  let lastWidth = window.innerWidth;
  window.addEventListener("resize", () => {
    if (window.innerWidth !== lastWidth) {
      lastWidth = window.innerWidth;
      draw();
    }
  });
})();
