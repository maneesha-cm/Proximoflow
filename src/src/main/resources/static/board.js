// Drag a card to another column. It submits the card's own form, so the security token is included.
document.querySelectorAll('.task[draggable="true"]').forEach(card =>
  card.addEventListener('dragstart', e => e.dataTransfer.setData('text/plain', card.dataset.id)));

document.querySelectorAll('.col').forEach(col => {
  col.addEventListener('dragover', e => { e.preventDefault(); col.classList.add('over'); });
  col.addEventListener('dragleave', () => col.classList.remove('over'));
  col.addEventListener('drop', e => {
    e.preventDefault();
    col.classList.remove('over');
    const form = document.getElementById('move-' + e.dataTransfer.getData('text/plain'));
    if (!form) return;
    form.elements.status.value = col.dataset.status;
    form.requestSubmit();
  });
});