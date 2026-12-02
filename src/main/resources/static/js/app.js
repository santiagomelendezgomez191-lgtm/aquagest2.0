// Resalta el enlace activo del menú y pone la inicial del usuario en el avatar.
document.addEventListener('DOMContentLoaded', function () {
  var path = window.location.pathname.replace(/\/+$/, '') || '/';
  document.querySelectorAll('#mainNav .nav-link').forEach(function (a) {
    var p = new URL(a.href).pathname.replace(/\/+$/, '') || '/';
    if (p === path) { a.classList.add('active'); a.setAttribute('aria-current', 'page'); }
  });
  var name = document.querySelector('[data-username]');
  var av = document.querySelector('[data-avatar]');
  if (name && av && name.textContent.trim()) av.textContent = name.textContent.trim().charAt(0).toUpperCase();

  // Las alertas de éxito se ocultan solas
  document.querySelectorAll('.alert-ag.ok').forEach(function (el) {
    setTimeout(function () { el.style.transition = 'opacity .6s'; el.style.opacity = '0'; setTimeout(function () { el.remove(); }, 650); }, 6000);
  });
});
