/**
 * Lleva el foco al control que aparece después de una acción explícita de la persona (abrir «No confirmar»,
 * «Revocar», «Responder»…). Reemplaza a autoFocus, que también movería el foco al cargar una página.
 * Es una referencia estable: React la invoca al montar el control y no en cada renderizado, así que no
 * le roba el foco a otro campo mientras la persona escribe.
 */
export function enfocarAlAparecer(elemento: HTMLElement | null): void {
  elemento?.focus()
}
