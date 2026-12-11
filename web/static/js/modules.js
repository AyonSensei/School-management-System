import {data as d, $, esc, page, params, role, admin, teacher, student, name, className, money, shortDate,
    field, select, hidden, form, heading, empty, table, tag, btn, modal, person, tiles, subjectRows, examRows,
    link} from './ui.js';
const groupSelect = () => select('Class', 'class', d.classes)
  , kids = () => select('Student', 'student', d.students.map(([id, n, group]) => [id, n + ' · ' + className(group) + ' · ' + id]))
  , openForm = (title, action, fields, label='Save changes') => btn(title, () => modal(title, form(action,
      fields, label)), 'primary');
const panel = (title, content, sub='') => '<section>' + heading(title, sub) + content + '</section>';
const filters = (label, rows) => '<label>' + esc(label) + '<select id="filter"><option value="">All</option>' +
    rows.map(r => '<option value="' + esc(r[0]) + '">' + esc(r[1]) + '</option>').join('') + '</select></label>';
const titles = rows => [...new Set(rows.map(r => r[1]))].map(t => [t, t])
  , taught = id => [...new Set(d.subjects.filter(s => s[3] === id).map(s => s[1]))].join(', ');
function filtered(fn) {
    $('filter').onchange = fn;
    fn();
}
function confirmRemoval(kind, r) {
    modal('Delete ' + kind + '?', '<p>This removes ' + esc(r[1]) +
        ' and dependent records. This action is permanent.</p>' + form('delete' + kind, hidden(kind, r[0]) +
        hidden('confirm', 'DELETE'), 'Delete profile'));
}

export function usernameField(value = '') {
    return field('Username (lowercase letters and digits)', 'username', 'text', value,
            'pattern="[a-z][a-z0-9]*" title="Start with a lowercase letter; use lowercase letters and digits only."');
}

export function directory() {
    let students = page === 'Students'
      , kind = students ? 'student' : 'teacher'
      , list = d[page.toLowerCase()];
    let fields = field('Full name', 'name') + (students ? groupSelect() : '');
    $('directory').innerHTML = '<div class="bar">' +
        heading(students ? 'Student directory' : 'Faculty directory', list.length + ' registered profiles') +
        openForm('Add ' + kind, 'add' + kind, fields, 'Register ' + kind) +
        '</div><div class="filters"><label>Find ' + kind +
        '<input id="lookup" type="search" placeholder="Name or record ID"></label>' +
        filters(students ? 'Class' : 'Assigned subject', students ? d.classes : titles(d.subjects)) +
        '</div><div id="rows"></div>';
    function profile(r) {
        let edit = form('rename' + kind, hidden(kind, r[0]) + field('Full name', 'name', 'text', r[1]),
            'Update name');
        let extra = students ? '<p>Class · ' + esc(className(r[2])) + '</p>' : '<p>Subjects · ' +
            esc(taught(r[0]) || 'No assignments') + '</p>' +
            form('contact', hidden('teacher', r[0]) +
            '<label>Contact information<input name="contact" value="' + esc(r[2]) + '"></label>', 'Save contact');
        const codeForm = form('issuecode', hidden('member', r[0]),
            r[students ? 5 : 3] ? 'Issue recovery code' : 'Reissue activation code');
        modal(r[1], tag(r[0]) + extra + edit + codeForm + btn('Delete ' + kind, () => confirmRemoval(kind, r), 'danger'));
    }
    const render = () => {
        let q = $('lookup').value.toLowerCase()
          , f = $('filter').value;
        $('rows').innerHTML = table(['Name', 'Record ID', students ? 'Class' : 'Subjects',
            students ? 'Username' : 'Contact', ''], list.filter(r => (r[1].toLowerCase().includes(q) ||
            r[0].toLowerCase().includes(q) || (students && r[5].toLowerCase().includes(q))) && (!f ||
            (students ? r[2] === f : d.subjects.some(s => s[1] === f &&
            s[3] === r[0])))).map(r => [person(r[1]), esc(r[0]),
            students ? esc(className(r[2])) : esc(taught(r[0]) || 'Unassigned'), students ? esc(r[5] || "Awaiting activation") : esc(r[2] || 'Not provided'), btn('View profile',
            () => profile(r), 'textbtn')]), 'No matching profiles.');
    }
    ;
    $('lookup').value = params.get('q') || '';
    $('lookup').oninput = render;
    filtered(render);
    let selected = list.find(r => r[0] === params.get('id'));
    if (selected)
        profile(selected);
}

function classRegister() {
    const cards = d.classes.map(([id, title]) => {
        const subjects = d.subjects.filter(subject => subject[2] === id);
        const students = d.students.filter(student => student[2] === id).length;
        const rows = subjects.map(([, subject, , teacherId]) => [
            esc(subject),
            teacherId ? esc(name('teachers', teacherId)) : tag('Unassigned', 'warn')
        ]);
        const displayName = /^\d+$/.test(title) ? 'Class ' + title : title;
        return '<article class="classCard"><header class="classCardHead"><h3>' +
            esc(displayName) + '</h3>' + tag(id) + '</header><p class="classCounts">' +
            (admin ? students + (students === 1 ? ' student' : ' students') + ' · ' : '') +
            subjects.length + (subjects.length === 1 ? ' subject' : ' subjects') + '</p>' +
            table(['Subject', 'Assigned teacher'], rows, 'No subjects added to this class yet.') + '</article>';
    });
    if (student) return cards.join('') || empty('No class assigned yet.');
    const toolbar = '<div class="bar">' + heading('Class register') + '<div class="classActions">' +
        link('Subjects', 'Manage subjects →') +
        openForm('Add class', 'class', field('Class / section name', 'name')) + '</div></div>';
    return toolbar + (cards.length ? '<div class="classGrid">' + cards.join('') + '</div>' :
        empty('Add your first class to start its register.'));
}

export function catalog() {
    if (page === 'Classes') {
        $('catalog').innerHTML = classRegister();
        return;
    }
    const rows = d.subjects.map(([id, title, group, teacherId]) => [
        esc(title), esc(className(group)), esc(name('teachers', teacherId)),
        btn('Assign teacher', () => modal('Assign ' + title, form('assign',
            hidden('subject', id) + select('Teacher', 'teacher', d.teachers, teacherId),
            'Save assignment')), 'textbtn')
    ]);
    $('catalog').innerHTML = '<div class="bar">' + heading('Subject register') +
        openForm('Add subject', 'subject', groupSelect() + field('Subject name', 'name')) +
        '</div>' + table(['Subject', 'Class', 'Assigned teacher', ''], rows);
}

export function attendance() {
    const mark = !student ? openForm('Record attendance', 'attendance', kids() + field('Register date', 'date',
        'date', d.today, 'max=' + d.today) + select('Attendance', 'status', [['P', 'Present'], ['A', 'Absent']])) : '';
    $('att').innerHTML = '<div class="bar">' + heading('Daily register') + mark +
        '</div><div class="filters"><label>Date<input id="day" type="date" value="' + esc(d.today) +
        '"></label>' + filters('Class', d.classes) +
        '</div><div id="daily"></div><h2>Attendance history</h2><div id="hist"></div>';
    function draw() {
        let kids = d.students.filter(r => !$('filter').value || r[2] === $('filter').value)
          , ids = new Set(kids.map(r => r[0]))
          , hist = d.attendance.filter(r => ids.has(r[0]) && (!params.get('student') ||
              params.get('student') === r[0])).sort( (a, b) => b[1].localeCompare(a[1]))
          , today = hist.filter(r => r[1] === $('day').value);
        $('daily').innerHTML = tiles([['Present', today.filter(r => r[2]).length], ['Absent',
            today.filter(r => !r[2]).length], ['Unmarked', kids.length - today.length]]) + table(['Student',
            'Class', 'Status'], kids.map(s => {
            let a = today.find(r => r[0] === s[0]);
            return [person(s[1]), esc(className(s[2])), tag(a ? a[2] ? 'Present' : 'Absent' : 'Unmarked',
                a ? a[2] ? 'ok' : 'warn' : '')];
        }
        ));
        $('hist').innerHTML = table(['Date', 'Student', 'Status'], hist.map( ([id,date,p]) => [esc(date),
            esc(name('students', id)), tag(p ? 'Present' : 'Absent', p ? 'ok' : 'warn')]));
    }
    $('day').onchange = draw;
    filtered(draw);
}

export function results() {
    let create = admin ? openForm('Create examination', 'exam', groupSelect() + field('Exam title', 'name') +
        '<label>Exam date (optional)<input name="date" type="date"></label>') : '';
    let mark = !student ? openForm('Enter marks', 'mark', kids() + select('Examination', 'exam', examRows()) +
        select('Subject', 'subject', subjectRows()) + field('Score / 100', 'marks', 'number', '',
        'min=0 max=100 step=1')) : '';
    $('examView').innerHTML = panel('Examinations', '<div class="actions">' + create + mark + '</div>' +
        table(['Examination', 'Class', 'Date', 'Subjects'], d.exams.map(r => [esc(r[1]), esc(className(r[2])),
        esc(r[4] || 'Unscheduled'), r[3].length]))) + panel('Student marksheets', table(['Student',
        'Examination', 'Outcome', ''], d.sheets.filter(r => !params.get('student') ||
        params.get('student') === r[0]).map( ([id,ex,body]) => {
        let lines = body.split('\n')
          , title = name('exams', ex);
        return [person(name('students', id)), esc(title), esc(lines.at(-1)), btn('Open sheet',
            () => modal('Academic marksheet', '<div class="sheet"><small>' + esc(d.school) + '</small><h3>' +
            esc(name('students', id)) + '</h3><p>' + esc(title) + '</p>' + table(['Subject', 'Marks', 'Grade'],
            lines.slice(1, -1).map(l => l.split(' | ').map(esc))) + '<strong>' + esc(lines.at(-1)) +
            '</strong></div>'), 'textbtn')];
    }
    )));
}

export function finance() {
    let billed = d.students.reduce( (a, r) => a + r[3], 0)
      , paid = d.students.reduce( (a, r) => a + r[4], 0);
    $('ledger').innerHTML = tiles([['Tuition billed', money(billed)], ['Payments received', money(paid)],
        ['Outstanding', money(billed - paid)]]) + panel('Student balances', (admin ? '<div class="actions">' +
        openForm('Set tuition', 'tuition', kids() + field('Tuition amount', 'amount', 'number', '',
        'min=0 step=0.01')) + openForm('Record payment', 'payment', kids() + field('Payment amount', 'amount',
        'number', '', 'min=0.01 step=0.01')) + '</div>' : '') + table(['Student', 'Billed', 'Paid', 'Balance',
        'Status'], d.students.map(r => [person(r[1]), money(r[3]), money(r[4]), money(r[3] - r[4]),
        tag(!r[3] ? 'Unbilled' : r[3] > r[4] ? 'Outstanding' : 'Paid', r[3] > r[4] ? 'warn' : '')]))) +
        panel('Payment history', table(['Payment date', 'Student', 'Amount'],
        d.payments.filter(r => !params.get('student') || params.get('student') === r[0]).reverse().map( ([id,
        date,n]) => [esc(date), esc(name('students', id)), money(n)])));
}

export function routine() {
    let days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
    $('schedule').innerHTML = '<div class="bar">' + heading('Weekly timetable') +
        (admin ? openForm('Schedule lesson', 'schedule', select('Subject', 'subject', subjectRows()) +
        select('Day', 'day', days.map(x => [x, x])) + field('Start', 'start', 'time') + field('End', 'end',
        'time')) : '') + '</div>' + filters('Class', d.classes) + '<div id="week"></div>';
    filtered( () => {
        $('week').innerHTML = days.map(day => {
            let slots = d.routine.filter(r => r[3] === day && (!$('filter').value ||
                r[0] === $('filter').value)).sort( (a, b) => a[4].localeCompare(b[4]));
            return '<div class="day"><strong>' + day.slice(0, 3) + '</strong><div>' +
                (slots.length ? slots.map( ([c,s,t,,start,end,key]) => '<div class="lesson"><b>' + esc(start +
                ' – ' + end) + '</b><span>' + esc(name('subjects', s)) + '<small>' + esc(className(c) + ' · ' +
                name('teachers', t)) + '</small></span>' + (admin ? btn('Remove',
                () => modal('Remove this lesson?', form('remove', hidden('slot', key), 'Confirm removal')),
                'textbtn') : '') + '</div>').join('') : '<p>No lessons scheduled</p>') + '</div></div>';
        }
        ).join('');
    }
    );
}
