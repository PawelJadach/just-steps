(function () {
  var cfg = window.JUSTSTEPS_SITE;
  if (!cfg) return;

  document.querySelectorAll("[data-cfg]").forEach(function (el) {
    var key = el.getAttribute("data-cfg");
    var value = cfg[key];
    if (value == null) return;

    var as = el.getAttribute("data-cfg-as") || "text";
    if (as === "href") {
      el.setAttribute("href", value);
    } else if (as === "mailto") {
      el.setAttribute("href", "mailto:" + value);
      if (!el.textContent.trim()) el.textContent = value;
    } else {
      el.textContent = value;
    }
  });
})();
