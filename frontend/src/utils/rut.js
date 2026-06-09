export function computeDv(rut) {
  let sum = 0;
  let factor = 2;
  let number = rut;

  while (number > 0) {
    sum += (number % 10) * factor;
    number = Math.floor(number / 10);
    factor = factor === 7 ? 2 : factor + 1;
  }

  const remainder = 11 - (sum % 11);

  if (remainder === 11) return "0";
  if (remainder === 10) return "K";
  return String(remainder);
}

export function formatRut(rut, dv) {
  if (!rut) return "";
  return `${Number(rut).toLocaleString("es-CL")}-${dv}`;
}
