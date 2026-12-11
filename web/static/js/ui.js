export const data = JSON.parse(document.querySelector('#state').textContent);

export const $ = id => document.getElementById(id);

export const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[c]));

export const params = new URLSearchParams(location.search)
  , page = params.get('page') || 'Overview';

export const url = (p, args={}) => '/?' + new URLSearchParams({
    page: p,
    ...args
});

export const role = data.user?.[2]
  , admin = role === 'Admin'
  , teacher = role === 'Teacher'
  , student = role === 'Student';

export const name = (list, id) => data[list]?.find(r => r[0] === id)?.[1] || 'Unassigned';

export const className = id => name('classes', id);

export const money = v => Number(v).toLocaleString(undefined, {
    maximumFractionDigits: 2
});

export const shortDate = d => new Date(d + 'T12:00:00').toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short'
});

export const hidden = (k, v) => '<input type="hidden" name="' + esc(k) + '" value="' + esc(v) + '">';

export const field = (label, k, type='text', value='', extra='') => '<label>' + esc(label) + '<input name="' +
    esc(k) + '" type="' + type + '" value="' + esc(value) + '" ' + extra + ' required></label>';

export const select = (label, k, rows, selected='') => '<label>' + esc(label) + '<select required name="' +
    esc(k) + '"><option value="">Choose…</option>' + rows.map( ([id,n]) => '<option value="' + esc(id) + '" ' +
    (id === selected ? 'selected' : '') + '>' + esc(n) + '</option>').join('') + '</select></label>';

export const form = (action, fields, label) => '<form method="post" action="/" class="fields">' +
    hidden('action', action) + hidden('page', page) + fields + '<button class="primary">' + esc(label) +
    '</button></form>';

export const heading = (title, sub='') => '<div class="sectionHead"><div><h2>' + esc(title) + '</h2>' +
    (sub ? '<p>' + esc(sub) + '</p>' : '') + '</div></div>';

export const empty = text => '<p class="empty">' + esc(text) + '</p>';

export const table = (headers, rows,
    note='No records to display.') => rows.length ? '<div class="scroll"><table><thead><tr>' +
    headers.map(h => '<th>' + esc(h) + '</th>').join('') + '</tr></thead><tbody>' + rows.map(r => '<tr>' +
    r.map(c => '<td>' + c + '</td>').join('') + '</tr>').join('') + '</tbody></table></div>' : empty(note);

export const tag = (s, cls='') => '<span class="tag ' + cls + '">' + esc(s) + '</span>';

export const actions = new Map();
let key = 0;

export function btn(text, fn, cls='secondary') {
    let id = 'b' + key++;
    actions.set(id, fn);
    return '<button type="button" data-key="' + id + '" class="' + cls + '">' + esc(text) + '</button>';
}

export function modal(title, html) {
    $('dialogBody').innerHTML = '<h2>' + esc(title) + '</h2>' + html;
    attachPasswordToggles($('dialogBody'));
    if (!$('dialog').open)
        $('dialog').showModal();
}

export function initials(n) {
    return String(n).trim().split(/\s+/).slice(0, 2).map(x => x[0]).join('').toUpperCase();
}

export const person = n => '<span class="person"><span class="initial">' + esc(initials(n)) + '</span>' +
    esc(n) + '</span>';

export function toast(message, error) {
    if (!message)
        return;
    let t = $('toast');
    t.hidden = false;
    t.textContent = message;
    t.classList.toggle('error', !!error);
    setTimeout( () => t.hidden = true, 6000);
}

export const tiles = items => '<div class="tiles">' + items.map( ([k,v]) => '<div><small>' + esc(k) +
    '</small><strong>' + esc(v) + '</strong></div>').join('') + '</div>';

export const subjectRows = () => data.subjects.filter(s => !teacher || s[3] === data.user[0]).map(s => [s[0],
    s[1] + ' · ' + className(s[2])]);

export const examRows = () => data.exams.map(s => [s[0], s[1] + ' · ' + className(s[2])]);

export function link(p, title, args={}) {
    return '<a href="' + esc(url(p, args)) + '">' + esc(title) + '</a>';
}
document.addEventListener('click', ev => {
    const b = ev.target.closest('[data-key]');
    if (b)
        actions.get(b.dataset.key)?.();
}
);
document.addEventListener('submit', ev => {
    let b = ev.submitter;
    if (b) {
        setTimeout(() => {
            b.disabled = true;
            b.textContent = 'Saving…';
        }, 0);
    }
}
);
window.addEventListener('pageshow', ev => {
    if (ev.persisted)
        location.reload();
}
);

let passwordFieldCount = 0;
function attachPasswordToggles(root) {
    for (const input of root.querySelectorAll('input[type="password"]')) {
        const label = input.closest('label');
        if (!label)
            continue;
        input.id ||= 'password-field-' + ++passwordFieldCount;
        label.htmlFor = input.id;
        const field = document.createElement('div');
        field.className = 'password-field';
        label.after(field);
        field.append(label, input);
        const toggle = document.createElement('button');
        toggle.type = 'button';
        toggle.textContent = 'Show';
        toggle.setAttribute('aria-controls', input.id);
        toggle.setAttribute('aria-label', 'Show password');
        toggle.addEventListener('click', () => {
            const reveal = input.type === 'password';
            input.type = reveal ? 'text' : 'password';
            toggle.textContent = reveal ? 'Hide' : 'Show';
            toggle.setAttribute('aria-label', toggle.textContent + ' password');
        }
        );
        field.append(toggle);
    }
}
attachPasswordToggles(document);
