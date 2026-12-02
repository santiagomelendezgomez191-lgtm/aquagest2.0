// Mostrar/ocultar contraseña, medidor de fortaleza y confirmación.
document.querySelectorAll('.pw-field .toggle').forEach(function (btn) {
  btn.addEventListener('click', function () {
    var input = btn.parentElement.querySelector('input');
    var show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    btn.textContent = show ? 'Ocultar' : 'Mostrar';
  });
});

var pw = document.querySelector('[data-pw-new]');
if (pw) {
  var confirmInput = document.querySelector('[data-pw-confirm]');
  var meter = document.querySelector('.pw-meter span');
  var rules = {
    len: function (v) { return v.length >= 8; },
    letter: function (v) { return /[A-Za-z]/.test(v); },
    digit: function (v) { return /\d/.test(v); }
  };
  function check() {
    var v = pw.value, score = 0;
    Object.keys(rules).forEach(function (k) {
      var ok = rules[k](v);
      var li = document.querySelector('[data-rule="' + k + '"]');
      if (li) li.classList.toggle('ok', ok);
      if (ok) score++;
    });
    if (v.length >= 12) score++;
    if (/[^A-Za-z0-9]/.test(v)) score++;
    if (meter) {
      meter.style.width = (score / 5 * 100) + '%';
      meter.style.background = score <= 2 ? '#ff6b4a' : score <= 3 ? '#ffc24b' : '#19c6d9';
    }
    if (confirmInput) {
      confirmInput.setCustomValidity(confirmInput.value && confirmInput.value !== v ? 'Las contraseñas no coinciden' : '');
    }
  }
  pw.addEventListener('input', check);
  if (confirmInput) confirmInput.addEventListener('input', check);
}
