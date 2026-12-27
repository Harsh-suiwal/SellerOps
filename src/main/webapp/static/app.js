// Small helpers. Every page also works without them, except adding more rows to a form.
"use strict";

const money = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });

// ---------- Dark and light theme ----------
document.querySelectorAll("[data-theme-toggle]").forEach((button) => {
  button.addEventListener("click", () => {
    const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
    document.documentElement.dataset.theme = next;
    localStorage.setItem("theme", next);
  });
});

// ---------- Menu on small screens ----------
const rail = document.getElementById("menu");
const menuButton = document.querySelector("[data-menu-toggle]");
if (rail && menuButton) {
  const shade = document.querySelector(".rail-shade");
  const setOpen = (open) => {
    rail.classList.toggle("open", open);
    shade.hidden = !open;
    menuButton.setAttribute("aria-expanded", String(open));
    if (open) {
      rail.querySelector("nav a").focus();
    }
  };
  menuButton.addEventListener("click", () => setOpen(!rail.classList.contains("open")));
  shade.addEventListener("click", () => setOpen(false));
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && rail.classList.contains("open")) {
      setOpen(false);
      menuButton.focus();
    }
  });
}

// ---------- Confirmation before actions that are hard to undo ----------
const dialog = document.getElementById("confirm");
document.querySelectorAll("form[data-confirm]").forEach((form) => {
  form.addEventListener("submit", (event) => {
    if (form.dataset.confirmed) {
      return;
    }
    event.preventDefault();
    dialog.querySelector("h2").textContent = form.dataset.confirmTitle;
    dialog.querySelector("p").textContent = form.dataset.confirm;
    const yes = dialog.querySelector("[data-yes]");
    yes.textContent = form.dataset.confirmTitle;
    yes.onclick = () => {
      form.dataset.confirmed = "yes";
      dialog.close();
      form.requestSubmit();
    };
    dialog.showModal();
  });
});
if (dialog) {
  dialog.querySelector("[data-no]").addEventListener("click", () => dialog.close());
}

// ---------- A second click does nothing while the first one is being sent ----------
document.addEventListener("submit", (event) => {
  if (!event.defaultPrevented && event.target.method === "post") {
    event.target.querySelectorAll("button[type=submit], button:not([type])").forEach((button) => {
      button.disabled = true;
    });
  }
});
window.addEventListener("pageshow", () => {
  document.querySelectorAll("form button[disabled]").forEach((button) => { button.disabled = false; });
});

// ---------- Filters apply as soon as a choice changes ----------
document.querySelectorAll("form.filters select").forEach((select) => {
  select.addEventListener("change", () => select.form.requestSubmit());
});

// ---------- Forms with several rows ----------
document.querySelectorAll("[data-rows]").forEach((list) => {
  const form = list.closest("form");
  const template = form.querySelector("template");
  const warehouse = form.querySelector("[name=warehouseId]");
  let nextIndex = list.children.length;

  const addRow = (source) => {
    const holder = document.createElement("template");
    holder.innerHTML = template.innerHTML.replaceAll("__i__", nextIndex++);
    const row = holder.content.firstElementChild;
    if (source) {
      // A new batch for the same product, on the receiving page.
      row.querySelector("[data-line-id]").value = source.querySelector("[data-line-id]").value;
      row.querySelector("[data-line-name]").textContent = source.querySelector("[data-line-name]").textContent;
      source.after(row);
    } else {
      list.append(row);
    }
    row.querySelector("select, input:not([type=hidden])").focus();
    update();
  };

  // The available units depend on the chosen warehouse. data-stock looks like "1:20,2:5".
  const available = (option) => {
    const entry = (option.dataset.stock || "").split(",").find((part) => part.startsWith(warehouse.value + ":"));
    return entry ? Number(entry.split(":")[1]) : 0;
  };

  const update = () => {
    let total = 0;
    list.querySelectorAll("[data-row]").forEach((row) => {
      const option = row.querySelector("select")?.selectedOptions[0];
      const quantity = Number(row.querySelector("[data-quantity]").value) || 0;
      const cost = row.querySelector("[data-cost]");
      const price = cost ? Number(cost.value) || 0 : Number(option?.dataset.price) || 0;
      total += price * quantity;
      const value = row.querySelector("[data-row-value]");
      if (value) {
        value.textContent = price * quantity ? money.format(price * quantity) : "";
      }
      const hint = row.querySelector("[data-stock-hint]");
      if (hint) {
        const chosen = option && option.value && warehouse.value;
        const units = chosen ? available(option) : 0;
        hint.textContent = chosen ? units + " available" + (quantity > units ? ", not enough" : "") : "";
        hint.classList.toggle("short", Boolean(chosen) && quantity > units);
      }
    });
    const totalBox = form.querySelector("[data-total]");
    if (totalBox) {
      totalBox.textContent = money.format(total);
    }
  };

  form.querySelector("[data-add-row]")?.addEventListener("click", () => addRow());
  list.addEventListener("click", (event) => {
    const row = event.target.closest("[data-row]");
    if (event.target.closest("[data-split-row]")) {
      addRow(row);
    } else if (event.target.closest("[data-remove-row]")) {
      // Empty the row instead of removing it, so the row numbers stay in order.
      row.querySelectorAll("select, input:not([type=hidden])").forEach((input) => { input.value = ""; });
      row.hidden = list.querySelectorAll("[data-row]:not([hidden])").length > 1;
      update();
    }
  });
  form.addEventListener("input", update);
  form.addEventListener("change", update);
  update();
});

// ---------- Demo logins ----------
document.querySelectorAll("[data-demo-email]").forEach((button) => {
  button.addEventListener("click", () => {
    document.getElementById("email").value = button.dataset.demoEmail;
    document.getElementById("password").value = button.dataset.demoPassword;
    document.getElementById("email").form.requestSubmit();
  });
});
