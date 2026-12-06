import {data as d, $, esc, page, role, admin, teacher, student, params, name, url, field, form, heading, empty,
    btn, modal, initials, toast, link, table} from './ui.js';
import {dashboard, events} from './dashboard.js';
import {directory, catalog, attendance, results, finance, routine, usernameField} from './modules.js';
toast(d.notice, d.error);
if ($('loginAction')) {
    if (!d.setup) $('activationLink').hidden = false;
    if (d.activating) {
        const login = $('loginAction');
        login.value = 'activate';
        $('loginTitle').textContent = 'Activate or recover account';
        $('loginHelp').textContent = 'Enter your student or teacher ID and the one-time code from your administrator. Choose your username and password.';
        login.insertAdjacentHTML('afterend', field('Student or teacher ID','member') + field('One-time code','code'));
        const username = login.form.elements.name;
        username.parentElement.firstChild.textContent = 'Choose username (lowercase letters and digits)';
        username.pattern = '[a-z][a-z0-9]*';
        login.form.elements.password.autocomplete = 'new-password';
        login.form.elements.password.minLength = 8;
        $('activationLink').textContent = 'Back to sign in';
        $('activationLink').href = '/';
    } else if (d.setup) {
        $('loginAction').value = 'setup';
        $('loginTitle').textContent = 'Create administrator';
        $('loginHelp').textContent = 'Choose a login name and a password of at least eight characters.';
    }
} else {
    const names = {
        Overview: 'Dashboard',
        Students: 'Student management',
        Teachers: 'Teacher management',
        Classes: student ? 'My class' : 'Class & section',
        Subjects: 'Subject management',
        Attendance: 'Attendance',
        Results: 'Examinations & results',
        Fees: 'Fees & payments',
        Routine: 'Class routine',
        Reports: 'Reports',
        Settings: 'Settings',
        'Course demo': 'Course demonstration'
    };
    const glyph = {
        Overview: '',
        Students: '',
        Teachers: '',
        Classes: '',
        Subjects: '',
        Attendance: '',
        Results: '',
        Fees: '',
        Routine: '',
        Reports: '',
        Settings: ''
    };
    let groups = [['Workspace', ['Overview', ...(admin ? ['Students', 'Teachers', 'Classes',
        'Subjects'] : student ? ['Classes'] : [])]], ['Academic operations', ['Attendance', 'Results', ...(!teacher ? ['Fees'] : []),
        'Routine']], ['Administration', ['Reports', 'Settings']]];
    let pages = groups.flatMap(g => g[1]);
    $('nav').innerHTML = groups.map( ([label,list]) => '<small>' + label + '</small>' +
        list.map(k => '<a title="' + esc(names[k]) + '" ' + (k === page ? 'aria-current="page"' : '') +
        ' href="' + url(k) + '"><i aria-hidden="true">' + glyph[k] + '</i><span>' + esc(names[k]) +
        '</span></a>').join('')).join('');
    $('school').textContent = d.school;
    $('title').textContent = names[page] || 'Dashboard';
    $('crumb').textContent = $('title').textContent;
    $('eyebrow').textContent = role + ' workspace';
    $('account').textContent = initials(d.user[1]);
    $('date').textContent = new Date(d.today + 'T12:00:00').toLocaleDateString('en-GB', {
        weekday: 'long',
        day: 'numeric',
        month: 'long',
        year: 'numeric'
    });
    function search() {
        modal('Search workspace',
            '<label>Pages, people and subjects<input id="query" type="search" placeholder="Type a name or page…" autofocus></label><div id="matches"></div>');
        const draw = () => {
            let q = $('query').value.trim().toLowerCase();
            let entries = pages.map(k => [names[k], k, {}]);
            if (admin)
                for (let kind of ['students', 'teachers'])
                    for (let r of d[kind])
                        entries.push([r[1] + ' · ' + r[0], kind === 'students' ? 'Students' : 'Teachers', {
                            id: r[0]
                        }]);
            if (admin)
                for (let r of d.subjects)
                    entries.push([r[1] + ' · ' + name('classes', r[2]), 'Subjects', {}]);
            let matches = entries.filter(r => r[0].toLowerCase().includes(q)).slice(0, 12);
            $('matches').innerHTML = matches.length ? matches.map( ([text,k,args]) => link(k, text,
                args)).join('') : empty('No matches. Try a different name.');
        }
        ;
        $('query').oninput = draw;
        draw();
        $('query').focus();
    }
    $('searchOpen').onclick = search;
    document.addEventListener('keydown', ev => {
        if ((ev.ctrlKey || ev.metaKey) && ev.key.toLowerCase() === 'k') {
            ev.preventDefault();
            search();
        }
    }
    );
    $('bell').onclick = () => modal('Notifications', events().slice(0, 6).map( ([date,title,sub,
        p]) => '<div class="event"><time>' + esc(date) + '</time><div>' + link(p, title) + '<small>' +
        esc(sub) + '</small></div></div>').join('') || empty('You have no upcoming scheduled items.'));
    $('account').onclick = () => modal('Account', personDetails() + link('Settings', 'Account settings') +
        form('logout', '', 'Sign out'));
    function personDetails() {
        return '<p>' + esc(d.user[1]) + ' · ' + esc(role) + ' · ' + esc(d.user[0]) + '</p>';
    }
    const compact = () => matchMedia('(max-width:800px)').matches;
    if (!compact() && localStorage.getItem('compact') === 'yes')
        document.body.classList.add('compact');
    $('toggle').onclick = () => {
        if (compact())
            document.body.classList.toggle('mobileopen');
        else {
            document.body.classList.toggle('compact');
            localStorage.setItem('compact', document.body.classList.contains('compact') ? 'yes' : 'no');
        }
    }
    ;
    const dialog = $('dialog');
    let startedOnBackdrop = false;
    function onBackdrop(event) {
        const rect = dialog.getBoundingClientRect();
        return event.target === dialog && (event.clientX < rect.left || event.clientX >= rect.right ||
            event.clientY < rect.top || event.clientY >= rect.bottom);
    }
    dialog.querySelector('.close').onclick = () => dialog.close();
    dialog.addEventListener('pointerdown', event => {
        startedOnBackdrop = event.isPrimary && event.button === 0 && onBackdrop(event);
    });
    dialog.addEventListener('pointercancel', () => { startedOnBackdrop = false; });
    dialog.addEventListener('click', event => {
        if (startedOnBackdrop && onBackdrop(event) && !dialog.hasAttribute('data-access-code')) {
            dialog.close();
        }
        startedOnBackdrop = false;
    });
    dialog.addEventListener('close', () => {
        startedOnBackdrop = false;
        dialog.removeAttribute('data-access-code');
    });
    if (admin && d.issuedCode) {
        dialog.setAttribute('data-access-code', '');
        modal('Account access code', '<p>Share this privately with the account holder. The code works once and expires in 24 hours.</p>' +
            '<p>School ID / one-time code</p><code>' + esc(d.issuedCode) + '</code><p><button type="button" id="copyAccess" class="secondary">Copy ID and code</button></p>');
        $('copyAccess').onclick = async () => {
            try {
                await navigator.clipboard.writeText(d.issuedCode);
                $('copyAccess').textContent = 'Copied';
            } catch {
                const range = document.createRange();
                range.selectNodeContents(dialog.querySelector('code'));
                const selection = window.getSelection();
                selection.removeAllRanges();
                selection.addRange(range);
                $('copyAccess').textContent = 'Selected — press Ctrl+C';
            }
        };
    }
    const render = {
        Students: directory,
        Teachers: directory,
        Classes: catalog,
        Subjects: catalog,
        Attendance: attendance,
        Results: results,
        Fees: finance,
        Routine: routine
    };
    if (page === 'Course demo' && admin)
        $('tools').innerHTML = heading('Java course demonstration') + form('demo', '', 'Run demonstration') +
            (d.demo ? '<pre>' + esc(d.demo) + '</pre>' : '');
    else if (!pages.includes(page)) {
        location.replace(url('Overview'));
    } else if (page === 'Overview')
        dashboard();
    else if (page === 'Settings')
        $('tools').innerHTML = heading('Account details') + personDetails() + (admin ? form('settings',
            field('School name', 'name', 'text', d.school), 'Save school name') + link('Course demo',
            'Open Java course demonstration →') : (student || teacher) ? btn('Change my username', () => {
                const me = (student ? d.students : d.teachers).find(row => row[0] === d.user[0]);
                modal('Change my username', form('myusername', usernameField(me[student ? 5 : 3]) +
                    field('Current password','password','password'), 'Save username'));
            }) : '');
    else if (page === 'Reports') {
        let reports = [['Attendance register', 'Attendance', d.attendance.length + ' entries'],
            ['Student marksheets', 'Results', d.sheets.length + ' sheets'], ...(!teacher ? [['Payment ledger',
            'Fees', d.payments.length + ' payments']] : [])];
        $('tools').innerHTML = heading('Report library') + table(['Report', 'Coverage', ''], reports.map( ([t,k,
            n]) => [esc(t), esc(n), link(k, 'View report →')]));
    } else
        render[page]?.();
}
