'use strict';

const $ = id => document.getElementById(id);
const form = document.querySelector('form');
const editor = $('editor');
let page = 0, editing = null, revision = 0;

async function request(suffix = '', method = 'GET', body) {
  const response = await fetch('/api/movies' + suffix, {
    method, headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined
  });
  if (response.status === 204) return;
  const data = await response.json();
  if (!response.ok) {
    const fields = Object.entries(data.errors || {}).map(([key, msg]) => key + ' ' + msg);
    throw new Error(fields.join('. ') || data.detail || 'Unable to complete the request.');
  }
  return data;
}

function element(tag, css, text) {
  const node = document.createElement(tag);
  node.className = css;
  node.textContent = text;
  return node;
}

function row(movie) {
  const card = document.createElement('article');
  const title = element('div', 'title', '');
  title.append(element('h3', '', movie.title), element('div', 'details', movie.director));
  const edit = element('button', 'light', 'Edit');
  edit.setAttribute('aria-label', 'Edit ' + movie.title);
  edit.onclick = () => openEditor(movie);
  card.append(element('span', 'year', movie.releaseYear), title, element('div', 'genre', movie.genre),
    element('span', 'rating', movie.rating.toFixed(1)), edit);
  return card;
}

function showError(error) {
  $('error').textContent = error.message;
  $('error').hidden = false;
}

async function load() {
  const token = ++revision;
  const q = $('search').value.trim();
  $('error').hidden = true;
  try {
    const data = await request('?' + new URLSearchParams({ q, page, size: 8 }));
    if (token !== revision) return;
    if (page && !data.items.length) {
      page = Math.max(0, data.totalPages - 1);
      return load();
    }
    $('list').replaceChildren(...data.items.map(row));
    $('count').textContent = data.totalItems + (data.totalItems === 1 ? ' film' : ' films');
    $('empty').hidden = data.totalItems > 0;
    $('emptyTitle').textContent = q ? 'No matches' : 'Your catalogue is empty';
    $('emptyText').textContent = q ? 'Try another title or director.' :
      'Add your first film or try the catalogue with three fictional entries.';
    $('sample').hidden = !!q;
    document.querySelector('nav').hidden = data.totalPages < 2;
    $('page').textContent = (page + 1) + ' / ' + data.totalPages;
    $('prev').disabled = page === 0;
    $('next').disabled = page + 1 >= data.totalPages;
  } catch (error) {
    if (token === revision) showError(error);
  }
}

function openEditor(movie) {
  editing = movie;
  form.reset();
  if (movie) {
    for (const name of ['title', 'director', 'releaseYear', 'genre', 'rating']) {
      form.elements.namedItem(name).value = movie[name];
    }
  }
  $('heading').textContent = movie ? 'Edit movie' : 'Add movie';
  $('warning').textContent = '';
  $('remove').hidden = !movie;
  editor.showModal();
}

async function submit(remove) {
  $('save').disabled = $('remove').disabled = $('cancel').disabled = true;
  try {
    if (remove) {
      await request('/' + editing.id, 'DELETE');
    } else {
      const data = Object.fromEntries(new FormData(form));
      data.rating = Number(data.rating);
      data.releaseYear = Number(data.releaseYear);
      await request(editing ? '/' + editing.id : '', editing ? 'PUT' : 'POST', data);
      if (!editing) {
        page = 0;
        $('search').value = '';
      }
    }
    editor.close();
    await load();
  } catch (error) {
    $('warning').textContent = error.message;
  } finally {
    $('save').disabled = $('remove').disabled = $('cancel').disabled = false;
  }
}

form.onsubmit = event => { event.preventDefault(); submit(false); };
$('add').onclick = () => openEditor(null);
$('cancel').onclick = () => editor.close();
$('remove').onclick = () => {
  if (editing && confirm('Delete “' + editing.title + '” from the catalogue?')) submit(true);
};
$('search').oninput = () => { page = 0; load(); };
$('prev').onclick = () => { --page; load(); };
$('next').onclick = () => { ++page; load(); };
$('sample').onclick = async () => {
  $('sample').disabled = true;
  try {
    for (const movie of [
      { title: 'Blue Hour', director: 'Anu Das', genre: 'Drama', releaseYear: 2024, rating: 8.4 },
      { title: 'The Last Platform', director: 'Ari Kumar', genre: 'Mystery', releaseYear: 2023, rating: 7.9 },
      { title: 'A Letter from the Coast', director: 'Maya Rao', genre: 'Adventure', releaseYear: 2025, rating: 8.7 }
    ]) await request('', 'POST', movie);
    await load();
  } catch (error) {
    await load();
    showError(error);
  } finally {
    $('sample').disabled = false;
  }
};
load();
