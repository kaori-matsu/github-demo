'use strict';

// 画面設計書の動きを確かめるためのプロトタイプ。
// データは保存しない（再読み込みで初期状態に戻る）。

const LISTS = [
  { id: 'todo', name: '未着手' },
  { id: 'doing', name: '進行中' },
  { id: 'done', name: '完了' },
];

const MSG_01 = 'タイトルを入力してください';
const MSG_02 = 'このカードを削除しますか？';

// ===== 日付 =====

// Date を "YYYY-MM-DD" にする（<input type="date"> と同じ形式）
function toDateString(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

function todayString() {
  return toDateString(new Date());
}

function daysFromToday(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return toDateString(date);
}

// 表示ルール：今年は「期日 12/20」、ほかの年は「期日 2027/1/5」
function formatDue(due) {
  const [y, m, d] = due.split('-').map(Number);
  if (y === new Date().getFullYear()) {
    return `期日 ${m}/${d}`;
  }
  return `期日 ${y}/${m}/${d}`;
}

// 表示ルール：期日が今日より前なら期日切れ（当日は含まない）
function isOverdue(due) {
  return due !== '' && due < todayString();
}

// ===== ダミーデータ（表示ルールを確かめられるように用意） =====

let nextId = 1;

function makeCard(title, due, listId) {
  return { id: String(nextId++), title, due, listId };
}

const LONG_TITLE = (
  'タイトルが長いときに、折り返して全文が表示されるかを確かめるためのカードです。'.repeat(2)
).slice(0, 50);

let cards = [
  makeCard('資料を作る', daysFromToday(7), 'todo'),
  makeCard('本を読む', '', 'todo'),
  makeCard('今日が期日（赤くならない）', daysFromToday(0), 'todo'),
  makeCard('来年の計画を立てる', `${new Date().getFullYear() + 1}-01-05`, 'todo'),
  makeCard(LONG_TITLE, '', 'todo'),
  makeCard('勉強する', daysFromToday(-1), 'doing'),
  makeCard('買い物', daysFromToday(-3), 'done'),
];

// ===== 画面の状態 =====

// 開いている入力欄。一度に1つだけ。
//   追加欄：{ type: 'add', listId, title, due, error }
//   編集欄：{ type: 'edit', cardId, title, due, error }
let openForm = null;
let focusPending = false;
let draggingId = null;

// ===== 描画 =====

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

// 画面全体を作り直す。
// keepDraft が true のときは、開いている入力欄の書きかけの内容を残す。
function render(keepDraft = false) {
  if (keepDraft) saveDraft();

  const board = document.getElementById('board');
  board.textContent = '';
  for (const list of LISTS) {
    board.appendChild(renderList(list));
  }

  if (focusPending) {
    const input = document.querySelector('.card-form .input-title');
    if (input) input.focus();
    focusPending = false;
  }
}

function saveDraft() {
  const form = document.querySelector('.card-form');
  if (!form || !openForm) return;
  openForm.title = form.querySelector('.input-title').value;
  openForm.due = form.querySelector('.input-due').value;
}

function renderList(list) {
  const section = el('section', 'list');
  const listCards = cards.filter((card) => card.listId === list.id);

  // D-2 リスト名、D-3 カード枚数、［期日順］ボタン
  const header = el('div', 'list-header');
  header.appendChild(el('h2', 'list-name', `${list.name} (${listCards.length})`));
  const sortButton = el('button', 'btn-sort', '期日順');
  sortButton.title = '期日の近い順に並べ替える（期日なしは最後）';
  sortButton.addEventListener('click', () => sortByDue(list.id));
  header.appendChild(sortButton);
  section.appendChild(header);

  const body = el('div', 'list-cards');
  for (const card of listCards) {
    const isEditing = openForm && openForm.type === 'edit' && openForm.cardId === card.id;
    const node = isEditing ? renderForm() : renderCard(card);
    node.dataset.cardId = card.id; // 並べ替えのときに、どのカードの前に入れるかを調べるため
    body.appendChild(node);
  }
  section.appendChild(body);

  // SC-01-A 追加欄、または B-1「+ カードを追加」
  if (openForm && openForm.type === 'add' && openForm.listId === list.id) {
    body.appendChild(renderForm());
  } else {
    const addButton = el('button', 'btn-add-card', '+ カードを追加');
    addButton.addEventListener('click', () => openAddForm(list.id)); // E-2
    section.appendChild(addButton);
  }

  setUpDropTarget(section, list.id);
  return section;
}

function renderCard(card) {
  const node = el('div', 'card');
  node.draggable = true;

  node.appendChild(el('p', 'card-title', card.title)); // D-4

  if (card.due !== '') { // D-5（期日がないときは表示しない）
    const className = isOverdue(card.due) ? 'card-due overdue' : 'card-due';
    node.appendChild(el('p', className, formatDue(card.due)));
  }

  const actions = el('div', 'card-actions');
  const editButton = el('button', 'btn-small', '編集'); // B-2
  editButton.addEventListener('click', () => openEditForm(card)); // E-6
  const deleteButton = el('button', 'btn-small', '削除'); // B-3
  deleteButton.addEventListener('click', () => deleteCard(card)); // E-7
  actions.append(editButton, deleteButton);
  node.appendChild(actions);

  // E-10 ドラッグ開始：つかんだカードを半透明にする
  node.addEventListener('dragstart', (event) => {
    draggingId = card.id;
    event.dataTransfer.effectAllowed = 'move';
    event.dataTransfer.setData('text/plain', card.id);
    // すぐに半透明にすると、マウスについてくる画像まで薄くなるので少し遅らせる
    setTimeout(() => node.classList.add('dragging'), 0);
  });
  node.addEventListener('dragend', endDrag);

  return node;
}

// SC-01-A / SC-01-B 追加欄・編集欄
function renderForm() {
  const isAdd = openForm.type === 'add';
  const form = el('div', 'card-form');

  const titleInput = el('input', 'input-title'); // I-1
  titleInput.type = 'text';
  titleInput.maxLength = 50;
  titleInput.placeholder = 'タイトル';
  titleInput.value = openForm.title;

  const dueInput = el('input', 'input-due'); // I-2
  dueInput.type = 'date';
  dueInput.value = openForm.due;

  const error = el('p', 'form-error', openForm.error); // MSG-01 の表示場所

  const buttons = el('div', 'form-buttons');
  const okButton = el('button', 'btn-primary', isAdd ? '追加' : '保存'); // B-4
  const cancelButton = el('button', 'btn-secondary', 'キャンセル'); // B-5
  buttons.append(okButton, cancelButton);

  form.append(titleInput, dueInput, error, buttons);

  // E-3 / E-4：ボタン、またはタイトル欄で Enter
  okButton.addEventListener('click', () => submitForm(form));
  titleInput.addEventListener('keydown', (event) => {
    // 日本語入力の変換を確定する Enter では送信しない
    if (event.key === 'Enter' && !event.isComposing) submitForm(form);
  });

  // E-5：キャンセル、または Esc
  cancelButton.addEventListener('click', closeForm);
  form.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && !event.isComposing) closeForm();
  });

  // 仮決め：入力し直したらエラーを消す
  titleInput.addEventListener('input', () => {
    openForm.error = '';
    error.textContent = '';
  });

  return form;
}

// ===== 操作 =====

// E-2：ほかの入力欄が開いていれば、変更を捨てて閉じる
function openAddForm(listId) {
  openForm = { type: 'add', listId, title: '', due: '', error: '' };
  focusPending = true;
  render();
}

// E-6：ほかの入力欄が開いていれば、変更を捨てて閉じる
function openEditForm(card) {
  openForm = { type: 'edit', cardId: card.id, title: card.title, due: card.due, error: '' };
  focusPending = true;
  render();
}

function closeForm() {
  openForm = null;
  render();
}

function submitForm(form) {
  const titleInput = form.querySelector('.input-title');
  const title = titleInput.value.trim(); // 前後の空白は取り除く
  const due = form.querySelector('.input-due').value;

  if (title === '') {
    openForm.error = MSG_01;
    form.querySelector('.form-error').textContent = MSG_01;
    titleInput.focus();
    return;
  }

  if (openForm.type === 'add') {
    cards.push(makeCard(title, due, openForm.listId)); // リストの一番下に追加
  } else {
    const card = cards.find((c) => c.id === openForm.cardId);
    card.title = title;
    card.due = due;
  }
  closeForm();
}

// E-7〜E-9
function deleteCard(card) {
  if (!confirm(MSG_02)) return;
  cards = cards.filter((c) => c.id !== card.id);
  render(true);
}

// ［期日順］：そのリストのカードを、期日の近い順に1回だけ並べ替える。
// 期日なしは最後。期日が同じなら今の順番のまま。
function sortByDue(listId) {
  const inList = cards.filter((c) => c.listId === listId);
  const sorted = [...inList].sort((a, b) => {
    if (a.due === b.due) return 0;
    if (a.due === '') return 1;
    if (b.due === '') return -1;
    return a.due < b.due ? -1 : 1;
  });
  // ほかのリストのカードはそのままにして、このリストの分だけ並べ替えた順に入れ直す
  let i = 0;
  cards = cards.map((c) => (c.listId === listId ? sorted[i++] : c));
  render(true);
}

// ===== ドラッグ＆ドロップ =====

// 入る位置を示す線（1本だけ作って使い回す）
const dropIndicator = el('div', 'drop-indicator');
// 離したときに入る場所：{ listId, beforeId }（beforeId が null ならリストの一番下）
let dropTarget = null;

function setUpDropTarget(section, listId) {
  // E-11：ドラッグ中にリストの上に来たら、色を変えて、入る位置に線を出す
  section.addEventListener('dragover', (event) => {
    if (!draggingId) return;
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';
    section.classList.add('drag-over');
    showDropPosition(section, listId, event.clientY);
  });

  section.addEventListener('dragleave', (event) => {
    if (!section.contains(event.relatedTarget)) {
      section.classList.remove('drag-over');
      dropIndicator.remove();
      dropTarget = null;
    }
  });

  // E-12：離した位置にカードを入れる（同じリスト内の入れ替えも、別のリストへの移動も同じ）
  section.addEventListener('drop', (event) => {
    event.preventDefault();
    const card = cards.find((c) => c.id === draggingId);
    const target = dropTarget;
    endDrag();
    if (!card || !target || target.beforeId === card.id) return;

    cards = cards.filter((c) => c.id !== card.id);
    card.listId = target.listId;
    if (target.beforeId === null) {
      cards.push(card); // リストの一番下
    } else {
      const index = cards.findIndex((c) => c.id === target.beforeId);
      cards.splice(index, 0, card); // そのカードの前
    }
    render(true);
  });
}

// マウスの高さから、どのカードの前に入るかを決めて、そこに線を出す
function showDropPosition(section, listId, mouseY) {
  const body = section.querySelector('.list-cards');
  const items = [...body.querySelectorAll(':scope > [data-card-id]')]
    .filter((node) => node.dataset.cardId !== draggingId);

  // マウスがカードの上半分にあれば、そのカードの前に入る
  let before = null;
  for (const node of items) {
    const rect = node.getBoundingClientRect();
    if (mouseY < rect.top + rect.height / 2) {
      before = node;
      break;
    }
  }

  dropTarget = { listId, beforeId: before ? before.dataset.cardId : null };
  // 一番下のときは、追加欄が開いていればその前に線を出す
  const addForm = body.querySelector(':scope > .card-form:not([data-card-id])');
  body.insertBefore(dropIndicator, before || addForm);
}

// E-13：リストの外で離したときは、何もせず元に戻す
function endDrag() {
  draggingId = null;
  dropTarget = null;
  dropIndicator.remove();
  document.querySelectorAll('.dragging').forEach((node) => node.classList.remove('dragging'));
  document.querySelectorAll('.drag-over').forEach((node) => node.classList.remove('drag-over'));
}

// E-1：画面を開いたら表示する
render();
