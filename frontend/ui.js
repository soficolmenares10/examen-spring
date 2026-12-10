export function element(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

export function showAlert(node, message = '', type = 'error') {
  node.textContent = message;
  node.className = message ? 'alert alert-' + type : 'alert hidden';
}

export async function whileBusy(button, action) {
  button.disabled = true;

  try {
    await action();
  } finally {
    button.disabled = false;
  }
}

export function button(text, className, action) {
  const node = element('button', text, 'btn ' + className);
  node.type = 'button';
  node.addEventListener('click', action);
  return node;
}