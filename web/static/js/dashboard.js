import {data as d, $, esc, admin, teacher, student, money, shortDate, heading, empty, link, tiles, name,
    className} from './ui.js';
const offset = (date, n) => {
    let x = new Date(date + 'T12:00:00Z');
    x.setUTCDate(x.getUTCDate() + n);
    return x.toISOString().slice(0, 10);
}
;

export function events() {
    let days = ['SUNDAY', 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY']
      , events = [];
    for (let i = 0; i < 7; i++) {
        let date = offset(d.today, i)
          , day = days[new Date(date + 'T12:00:00Z').getUTCDay()];
        for (let[c,s,t,w,start] of d.routine)
            if (day === w)
                events.push([date, name('subjects', s), className(c) + ' · ' + start, 'Routine']);
    }
    for (let[,title,c,,date] of d.exams)
        if (date >= d.today)
            events.push([date, title, className(c) + ' · Examination', 'Results']);
    return events.sort( (a, b) => a[0].localeCompare(b[0]));
}

export function dashboard() {
    const today = d.attendance.filter(a => a[1] === d.today)
      , due = d.students.reduce( (s, r) => s + r[3] - r[4], 0);
    const metrics = [['Students', d.students.length, 'Enrolled'], ['Teachers', d.teachers.length, 'Faculty'],
        ['Classes', d.classes.length, 'Class groups'], ['Attendance',
        today.length ? Math.round(100 * today.filter(a => a[2]).length / today.length) + '%' : '—',
        'Present today'], ...(!teacher ? [['Pending fees', money(due), 'Outstanding']] : []), ['Examinations',
        d.exams.filter(e => e[4] >= d.today).length, 'Upcoming']];
    $('metrics').innerHTML = metrics.map( ([k,v,sub]) => '<article><small>' + k + '</small><strong>' + v +
        '</strong><span>' + sub + '</span></article>').join('');
    const days = Array.from({
        length: 7
    }, (_, i) => offset(d.today, i - 6))
      , series = days.map(day => {
        let a = d.attendance.filter(r => r[1] === day);
        return [a.filter(r => r[2]).length, a.filter(r => !r[2]).length];
    }
    )
      , max = Math.max(1, ...series.map(a => a[0] + a[1]));
    let grid = ''
      , bars = '';
    for (let i = 0; i <= 4; i++)
        grid += '<path class="gridline" d="M32 ' + (16 + i * 34) + ' H552"/>';
    for (let i = 0; i < 7; i++) {
        let x = 45 + i * 75
          , [p,a] = series[i]
          , h = p / max * 136
          , j = a / max * 136;
        bars += '<g><title>' + days[i] + ': ' + p + ' present, ' + a +
            ' absent</title><rect class="blueBar" x="' + x + '" y="' + (152 - h) + '" width="22" height="' + h +
            '"/><rect class="goldBar" x="' + (x + 23) + '" y="' + (152 - j) + '" width="13" height="' + j +
            '"/><text x="' + x + '" y="175">' + shortDate(days[i]) + '</text></g>';
    }
    $('trend').innerHTML = heading('Attendance analytics', 'Daily register · last seven days') +
        '<div class="legend"><span>Present</span><span>Absent</span></div><svg class="chart" role="img" aria-label="Daily present and absent counts" viewBox="0 0 570 187">' +
        grid + '<text x="4" y="21">' + max + '</text><text x="4" y="154">0</text>' + bars + '</svg>' +
        (!series.some(a => a[0] +
        a[1]) ? '<p class="caption">Attendance has yet to be recorded this week.</p>' : '');
    let upcoming = events().slice(0, 4);
    $('upcoming').innerHTML = heading('Academic calendar', 'Upcoming lessons and examinations') +
        (upcoming.length ? upcoming.map( ([date,title,sub,p]) => '<div class="event"><time>' + shortDate(date) +
        '</time><div>' + link(p, title) + '<small>' + esc(sub) +
        '</small></div></div>').join('') : empty('Scheduled lessons and dated examinations appear here.'));
    let counts = d.classes.map( ([id,n]) => [n, d.students.filter(r => r[2] === id).length]).sort( (a,
        b) => b[1] - a[1]);
    $('enrollment').innerHTML = heading('Student enrollment', 'Current students by class') +
        (counts.length ? counts.map( ([n,c]) => '<div class="enroll"><span>' + esc(n) +
        '</span><progress value="' + c + '" max="' + Math.max(1, ...counts.map(v => v[1])) +
        '"></progress><b>' + c + '</b></div>').join('') : empty('Create a class to start tracking enrollment.'));
    let logs = [...d.attendance.map( ([s,date,p]) => [date, 'Attendance', name('students', s) + ' · ' +
        (p ? 'Present' : 'Absent')]), ...d.payments.map( ([s,date,v]) => [date, 'Payment', name('students', s) +
        ' · ' + money(v)])].sort( (a, b) => b[0].localeCompare(a[0])).slice(0, 5);
    $('activity').innerHTML = heading('Recent activity', 'Latest dated records') +
        (logs.length ? logs.map( ([date,k,v]) => '<div class="activity"><small>' + esc(shortDate(date)) +
        '</small><div><b>' + k + '</b><p>' + esc(v) +
        '</p></div></div>').join('') : empty('Attendance and payment entries will appear here.'));
}
