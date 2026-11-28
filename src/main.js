/**
 * @file Interacciones del portafolio: reloj, experiencia, isla de navegación,
 * controles segmentados, animaciones de entrada, inclinación del iPhone y contacto.
 * Sin dependencias: solo APIs del navegador.
 */

const TIME_ZONE = "America/Bogota";
const INETUM_START = new Date(2025, 11, 15);
const CLOCK_INTERVAL_MS = 15000;
const ROTATOR_INTERVAL_MS = 2800;
const TOAST_DURATION_MS = 1800;
const MAIL_SUBJECT = "Hola David, te escribo desde tu portafolio";

const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

const timeFormatter = new Intl.DateTimeFormat("es-CO", {
  hour: "2-digit",
  minute: "2-digit",
  hourCycle: "h23",
  timeZone: TIME_ZONE,
});

const dateFormatter = new Intl.DateTimeFormat("es-CO", {
  weekday: "long",
  day: "numeric",
  month: "long",
  timeZone: TIME_ZONE,
});

let toastTimer = 0;

/**
 * Devuelve la forma singular o plural según la cantidad.
 * @param {number} count Cantidad de elementos.
 * @param {string} singular Forma en singular.
 * @param {string} plural Forma en plural.
 * @returns {string} La palabra que corresponde a la cantidad.
 */
function pluralize(count, singular, plural) {
  let word = plural;
  if (count === 1) {
    word = singular;
  }
  return word;
}

/**
 * Calcula los meses completos transcurridos entre dos fechas.
 * @param {Date} start Fecha inicial.
 * @param {Date} end Fecha final.
 * @returns {number} Meses completos, nunca negativo.
 */
function monthsBetween(start, end) {
  let months = (end.getFullYear() - start.getFullYear()) * 12 + (end.getMonth() - start.getMonth());
  if (end.getDate() < start.getDate()) {
    months -= 1;
  }
  return Math.max(months, 0);
}

/**
 * Convierte una cantidad de meses en texto: "11 meses", "1 año", "1 año y 2 meses".
 * @param {number} months Meses de experiencia.
 * @returns {string} Texto legible.
 */
function formatExperience(months) {
  const years = Math.floor(months / 12);
  const rest = months % 12;
  const yearsText = `${years} ${pluralize(years, "año", "años")}`;
  const monthsText = `${rest} ${pluralize(rest, "mes", "meses")}`;
  let text = monthsText;
  if (years > 0 && rest > 0) {
    text = `${yearsText} y ${monthsText}`;
  } else if (years > 0) {
    text = yearsText;
  }
  return text;
}

/**
 * Calcula el avance hacia el siguiente año de experiencia, en porcentaje.
 * Un año exacto cuenta como anillo completo.
 * @param {number} months Meses de experiencia.
 * @returns {number} Porcentaje entre 0 y 100.
 */
function yearProgress(months) {
  let progress = ((months % 12) / 12) * 100;
  if (months > 0 && months % 12 === 0) {
    progress = 100;
  }
  return Math.round(progress);
}

/**
 * Escribe el mismo texto en todos los elementos que coinciden con el selector.
 * @param {string} selector Selector CSS.
 * @param {string} text Texto a escribir.
 */
function setText(selector, text) {
  document.querySelectorAll(selector).forEach((element) => {
    element.textContent = text;
  });
}

/**
 * Actualiza la hora y la fecha de Colombia en la página.
 */
function updateClock() {
  const now = new Date();
  setText("[data-clock]", timeFormatter.format(now));
  setText("[data-date]", dateFormatter.format(now));
}

/**
 * Arranca el reloj en vivo.
 */
function initClock() {
  updateClock();
  window.setInterval(updateClock, CLOCK_INTERVAL_MS);
}

/**
 * Pinta el tiempo en Inetum: textos, contador del widget y anillo de progreso.
 */
function initExperience() {
  const months = monthsBetween(INETUM_START, new Date());
  setText("[data-experience]", formatExperience(months));
  setText("[data-experience-months]", String(months));
  setText("[data-experience-unit]", pluralize(months, "mes", "meses"));
  document.querySelectorAll("[data-experience-ring]").forEach((ring) => {
    ring.setAttribute("stroke-dasharray", `${yearProgress(months)} 100`);
  });
}

/**
 * Oculta las imágenes que no cargan (por ejemplo, si aún no existe public/foto.jpg)
 * para que se vean las iniciales y el degradado de respaldo.
 */
function initPhotoFallback() {
  document.querySelectorAll("img[data-fallback]").forEach((image) => {
    const hide = () => image.classList.add("hidden");
    if (image.complete && image.naturalWidth === 0) {
      hide();
    } else {
      image.addEventListener("error", hide, { once: true });
    }
  });
}

/**
 * Mueve la píldora de un control segmentado hasta el elemento activo.
 * La primera vez se coloca sin animación; después se desliza.
 * @param {HTMLElement} control Contenedor que tiene un [data-thumb].
 * @param {HTMLElement} target Elemento activo dentro del control.
 */
function moveThumb(control, target) {
  const thumb = control.querySelector("[data-thumb]");
  const targetBox = target.getBoundingClientRect();
  const canMove = thumb !== null && targetBox.width > 0;
  if (canMove) {
    const controlBox = control.getBoundingClientRect();
    const isFirstMove = control.dataset.ready !== "true";
    if (isFirstMove) {
      thumb.style.transition = "none";
    }
    thumb.style.width = `${targetBox.width}px`;
    thumb.style.transform = `translateX(${targetBox.left - controlBox.left + control.scrollLeft}px)`;
    thumb.classList.remove("opacity-0");
    if (isFirstMove) {
      thumb.getBoundingClientRect();
      thumb.style.transition = "";
      control.dataset.ready = "true";
    }
  }
}

/**
 * Recoloca las píldoras sin animación (al cambiar el tamaño o al cargar la fuente).
 */
function refreshThumbs() {
  document.querySelectorAll("[data-segmented]").forEach((control) => {
    const active = control.querySelector('[aria-current="true"], [aria-pressed="true"]');
    if (active) {
      control.dataset.ready = "false";
      moveThumb(control, active);
    }
  });
}

/**
 * Engancha el recálculo de píldoras a resize y a la carga de fuentes.
 */
function initThumbRefresh() {
  let frame = 0;
  window.addEventListener("resize", () => {
    window.cancelAnimationFrame(frame);
    frame = window.requestAnimationFrame(refreshThumbs);
  });
  document.fonts.ready.then(refreshThumbs);
}

/**
 * Marca una sección como activa en la isla (escritorio y móvil).
 * @param {HTMLElement} section Sección visible.
 */
function setActiveSection(section) {
  const hash = `#${section.id}`;
  document.querySelectorAll("[data-nav-link]").forEach((link) => {
    if (link.getAttribute("href") === hash) {
      link.setAttribute("aria-current", "true");
    } else {
      link.removeAttribute("aria-current");
    }
  });

  const control = document.querySelector('[data-segmented="nav"]');
  if (control) {
    const link = control.querySelector(`[href="${hash}"]`);
    if (link) {
      moveThumb(control, link);
    }
  }

  const label = section.dataset.section;
  if (label) {
    setText("[data-nav-current]", label);
  }
}

/**
 * Observa qué sección cruza el centro de la pantalla.
 */
function initSectionSpy() {
  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          setActiveSection(entry.target);
        }
      });
    },
    { rootMargin: "-45% 0px -50% 0px" },
  );
  document.querySelectorAll("main section[id]").forEach((section) => observer.observe(section));
}

/**
 * Abre o cierra la isla en móvil.
 * @param {HTMLElement} island Elemento nav de la isla.
 * @param {HTMLElement} toggle Botón que la controla.
 * @param {boolean} open Estado deseado.
 */
function setIslandOpen(island, toggle, open) {
  const menu = island.querySelector("#isla-menu");
  island.dataset.open = String(open);
  toggle.setAttribute("aria-expanded", String(open));
  if (open) {
    toggle.setAttribute("aria-label", "Cerrar menú");
  } else {
    toggle.setAttribute("aria-label", "Abrir menú");
  }
  if (menu) {
    menu.inert = !open;
  }
}

/**
 * Configura la isla expandible de móvil: botón, enlaces, Escape y clic fuera.
 */
function initIsland() {
  const island = document.getElementById("isla");
  const toggle = document.querySelector("[data-island-toggle]");
  if (island && toggle) {
    toggle.addEventListener("click", () => {
      setIslandOpen(island, toggle, island.dataset.open !== "true");
    });
    island.querySelectorAll("#isla-menu a").forEach((link) => {
      link.addEventListener("click", () => setIslandOpen(island, toggle, false));
    });
    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape") {
        setIslandOpen(island, toggle, false);
      }
    });
    document.addEventListener("click", (event) => {
      if (!island.contains(event.target)) {
        setIslandOpen(island, toggle, false);
      }
    });
  }
}

/**
 * Vuelve a lanzar la animación de entrada de un elemento.
 * @param {HTMLElement} element Elemento con [data-reveal].
 * @param {number} delay Retraso en milisegundos.
 */
function replayReveal(element, delay) {
  element.style.setProperty("--reveal-delay", `${delay}ms`);
  element.classList.remove("is-visible");
  element.getBoundingClientRect();
  element.classList.add("is-visible");
}

/**
 * Muestra solo los proyectos de la categoría elegida.
 * @param {string} category Categoría o "todos".
 */
function applyFilter(category) {
  let visibleIndex = 0;
  document.querySelectorAll("[data-category]").forEach((card) => {
    const matches = category === "todos" || card.dataset.category === category;
    card.classList.toggle("hidden", !matches);
    if (matches) {
      replayReveal(card, visibleIndex * 60);
      visibleIndex += 1;
    }
  });
}

/**
 * Configura el control segmentado que filtra los proyectos.
 */
function initProjectFilter() {
  const control = document.querySelector('[data-segmented="filter"]');
  if (control) {
    const buttons = control.querySelectorAll("[data-filter]");
    buttons.forEach((button) => {
      button.addEventListener("click", () => {
        buttons.forEach((other) => other.setAttribute("aria-pressed", String(other === button)));
        moveThumb(control, button);
        applyFilter(button.dataset.filter);
      });
    });
    const pressed = control.querySelector('[aria-pressed="true"]');
    if (pressed) {
      moveThumb(control, pressed);
    }
  }
}

/**
 * Hace aparecer los bloques al entrar en pantalla.
 */
function initReveal() {
  const items = document.querySelectorAll("[data-reveal]");
  const canAnimate = "IntersectionObserver" in window && !prefersReducedMotion.matches;
  if (canAnimate) {
    const observer = new IntersectionObserver(
      (entries, currentObserver) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            currentObserver.unobserve(entry.target);
          }
        });
      },
      { rootMargin: "0px 0px -8% 0px" },
    );
    items.forEach((item) => observer.observe(item));
  } else {
    items.forEach((item) => item.classList.add("is-visible"));
  }
}

/**
 * Rota los títulos bajo el nombre con un fundido suave.
 */
function initRotator() {
  const element = document.querySelector("[data-rotator]");
  const canRotate = element !== null && !prefersReducedMotion.matches;
  if (canRotate) {
    const words = JSON.parse(element.dataset.words);
    let index = 0;
    window.setInterval(() => {
      index = (index + 1) % words.length;
      element.classList.add("opacity-0", "translate-y-2");
      window.setTimeout(() => {
        element.textContent = words[index];
        element.classList.remove("opacity-0", "translate-y-2");
      }, 300);
    }, ROTATOR_INTERVAL_MS);
  }
}

/**
 * Inclina el iPhone en 3D siguiendo el puntero (solo con ratón y si se permite movimiento).
 */
function initTilt() {
  const area = document.querySelector("[data-tilt-area]");
  const card = document.querySelector("[data-tilt]");
  const hasFinePointer = window.matchMedia("(hover: hover) and (pointer: fine)").matches;
  const canTilt = area !== null && card !== null && hasFinePointer && !prefersReducedMotion.matches;
  if (canTilt) {
    area.addEventListener("pointermove", (event) => {
      const box = area.getBoundingClientRect();
      const x = (event.clientX - box.left) / box.width;
      const y = (event.clientY - box.top) / box.height;
      card.style.transform = `rotateX(${((0.5 - y) * 10).toFixed(2)}deg) rotateY(${((x - 0.5) * 12).toFixed(2)}deg)`;
      card.style.setProperty("--gx", `${(x * 100).toFixed(1)}%`);
      card.style.setProperty("--gy", `${(y * 100).toFixed(1)}%`);
    });
    area.addEventListener("pointerleave", () => {
      card.style.transform = "";
      card.style.removeProperty("--gx");
      card.style.removeProperty("--gy");
    });
  }
}

/**
 * Muestra un aviso flotante tipo HUD.
 * @param {string} text Texto del aviso.
 */
function showToast(text) {
  const toast = document.querySelector("[data-toast]");
  if (toast) {
    toast.textContent = text;
    toast.classList.remove("opacity-0", "translate-y-4");
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => {
      toast.classList.add("opacity-0", "translate-y-4");
    }, TOAST_DURATION_MS);
  }
}

/**
 * Devuelve el correo de contacto declarado en la sección de contacto.
 * @returns {string} Correo, o cadena vacía si no está.
 */
function getContactEmail() {
  const section = document.getElementById("contacto");
  let email = "";
  if (section && section.dataset.email) {
    email = section.dataset.email;
  }
  return email;
}

/**
 * Configura el botón que copia el correo al portapapeles.
 */
function initCopyEmail() {
  const button = document.querySelector("[data-copy-email]");
  const email = getContactEmail();
  if (button && email) {
    button.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(email);
        showToast("Correo copiado");
      } catch {
        showToast(email);
      }
    });
  }
}

/**
 * Ajusta la altura del área de texto a su contenido, como en iMessage.
 * @param {HTMLTextAreaElement} field Área de texto.
 */
function autoGrow(field) {
  field.style.height = "auto";
  field.style.height = `${field.scrollHeight}px`;
}

/**
 * Añade una burbuja enviada al chat.
 * @param {HTMLElement} chat Contenedor de mensajes.
 * @param {string} text Mensaje del visitante.
 */
function appendBubble(chat, text) {
  const bubble = document.createElement("p");
  const status = chat.querySelector("[data-delivered]");
  bubble.className = "bubble bubble-out pop-in mt-2";
  bubble.textContent = text;
  if (status) {
    chat.insertBefore(bubble, status);
    status.textContent = "Abriendo tu correo…";
  } else {
    chat.append(bubble);
  }
}

/**
 * Abre el cliente de correo con el mensaje listo.
 * @param {string} email Destinatario.
 * @param {string} message Cuerpo del correo.
 */
function openMail(email, message) {
  const subject = encodeURIComponent(MAIL_SUBJECT);
  const body = encodeURIComponent(message);
  window.location.href = `mailto:${email}?subject=${subject}&body=${body}`;
}

/**
 * Configura el chat de contacto: Enter envía, Shift+Enter hace salto de línea.
 */
function initContactForm() {
  const form = document.querySelector("[data-contact-form]");
  const chat = document.querySelector("[data-chat]");
  const email = getContactEmail();
  if (form && chat && email) {
    const field = form.querySelector("textarea");
    field.addEventListener("input", () => autoGrow(field));
    field.addEventListener("keydown", (event) => {
      const sendsMessage = event.key === "Enter" && !event.shiftKey && !event.isComposing;
      if (sendsMessage) {
        event.preventDefault();
        form.requestSubmit();
      }
    });
    form.addEventListener("submit", (event) => {
      event.preventDefault();
      const message = field.value.trim();
      if (message.length > 0) {
        appendBubble(chat, message);
        openMail(email, message);
        field.value = "";
        autoGrow(field);
      } else {
        field.focus();
      }
    });
  }
}

/**
 * Pone el año actual en el pie de página.
 */
function initYear() {
  setText("[data-year]", String(new Date().getFullYear()));
}

/**
 * Punto de entrada.
 */
function init() {
  initClock();
  initExperience();
  initPhotoFallback();
  initIsland();
  initSectionSpy();
  initProjectFilter();
  initThumbRefresh();
  initReveal();
  initRotator();
  initTilt();
  initCopyEmail();
  initContactForm();
  initYear();
}

init();
