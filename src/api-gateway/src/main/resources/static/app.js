const L = {
  type: { INTERNE: 'Interne', EXTERNE: 'Externe' },
  role: { SPONSOR: 'Sponsor', CLIENT: 'Client', UTILISATEUR_FINAL: 'Utilisateur final', MEMBRE_EQUIPE: 'Membre d\'équipe', FOURNISSEUR: 'Fournisseur', REGULATEUR: 'Régulateur' },
  level: { FAIBLE: 'Faible', ELEVE: 'Élevé' },
  strategy: { SATISFAIRE: 'Satisfaire', GERER_ETROITEMENT: 'Gérer étroitement', SURVEILLER: 'Surveiller', TENIR_INFORME: 'Tenir informé' },
  engagement: { NON_INFORME: 'Non informé', REFRACTAIRE: 'Réfractaire', NEUTRE: 'Neutre', FAVORABLE: 'Favorable', LEADER: 'Leader' },
};
const ZONES = {
  SATISFAIRE: { pouvoir: 'ELEVE', interet: 'FAIBLE' }, GERER_ETROITEMENT: { pouvoir: 'ELEVE', interet: 'ELEVE' },
  SURVEILLER: { pouvoir: 'FAIBLE', interet: 'FAIBLE' }, TENIR_INFORME: { pouvoir: 'FAIBLE', interet: 'ELEVE' },
};
const BASE = '/parties-prenantes';
const $ = id => document.getElementById(id);
const esc = v => String(v ?? '').replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const day = v => new Date(v).toLocaleDateString('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' });
const time = v => new Date(v).toLocaleString('fr-FR', { dateStyle: 'short', timeStyle: 'short' });
const initials = n => n.split(/\s+/).slice(0, 2).map(w => w[0]).join('').toUpperCase();
let people = [], selected = null, side = 'team', me = null;

async function api(method, url, body) {
  let r;
  try {
    r = await fetch(url, { method, headers: body ? { 'Content-Type': 'application/json' } : {}, body: body && JSON.stringify(body) });
  } catch { throw new Error('Le serveur ne répond pas. Vérifier qu\'il est démarré'); }
  const text = await r.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch {  }
  if (r.ok) return data;
  if (r.status === 400) throw new Error('Des champs sont manquants ou invalides');
  if (r.status === 503) throw new Error(data?.detail ? `${data.detail}. Rien n'a été enregistré` : 'Ce service est indisponible, réessayer dans un instant');
  throw new Error(data?.detail ?? `Erreur inattendue (${r.status})`);
}

function say(text, error = false) {
  $('message').textContent = text;
  $('message').className = error ? 'error' : '';
  $('message').hidden = !text;
}

const PROJECT = 'P1';
const color = level => `style="--c:var(--${level})"`;
const face = p => `<span class="face" ${color(p.engagementActuel)} aria-hidden="true">${esc(initials(p.nom))}</span>`;
const person = p => `<button class="person ${p.resistanceCritique ? 'critical' : ''}" draggable="true" data-open="${esc(p.id)}" aria-pressed="${p.id === selected}">${face(p)}<span>${esc(p.nom)}</span></button>`;

function drawTeam() {
  const critical = people.filter(p => p.resistanceCritique).length, todo = people.filter(p => !p.strategie);
  const n = people.length;
  $('summary').innerHTML = !n ? 'Aucune partie prenante dans ce projet'
    : `${n} partie${n > 1 ? 's' : ''} prenante${n > 1 ? 's' : ''}`
      + (critical ? `, <span class="alert">${critical} résistance${critical > 1 ? 's' : ''} critique${critical > 1 ? 's' : ''}</span>` : '')
      + (todo.length ? `, ${todo.length} à évaluer` : '');
  const zone = s => `<div class="zone ${s}" data-zone="${s}"><h3>${L.strategy[s]}</h3><div class="people">${people.filter(p => p.strategie === s).map(person).join('')}</div></div>`;
  $('map').innerHTML = `<div class="plane"><div class="axis y"><span>Pouvoir faible</span><span>Pouvoir élevé</span></div>
    ${zone('SATISFAIRE')}${zone('GERER_ETROITEMENT')}${zone('SURVEILLER')}${zone('TENIR_INFORME')}
    <div class="axis x"><span>Intérêt faible</span><span>Intérêt élevé</span></div></div>
    ${todo.length ? `<div class="tray"><h3>À évaluer : glisser sur la carte</h3><div class="people">${todo.map(person).join('')}</div></div>` : ''}
    <div class="legend">${Object.entries(L.engagement).map(([k, v]) => `<span ${color(k)}>${v}</span>`).join('')}</div>`;
  drawRows();
}

function drawRows() {
  const q = $('search').value.trim().toLowerCase();
  const shown = people.filter(p => `${p.nom} ${L.role[p.role]}`.toLowerCase().includes(q));
  $('rows').innerHTML = shown.map(p => `<tr><td><button data-open="${esc(p.id)}">${esc(p.nom)}</button><td>${L.role[p.role]}<td>${L.strategy[p.strategie] ?? 'À évaluer'}
    <td><span class="dot" ${color(p.engagementActuel)}>${L.engagement[p.engagementActuel]}${p.engagementSouhaite ? ` → ${L.engagement[p.engagementSouhaite]}` : ''}</span>`).join('')
    || `<tr><td colspan="4" class="muted">${q ? 'Aucun résultat pour cette recherche' : 'Le registre de ce projet est vide'}`;
}

const options = (map, value) => `<option value="">Choisir…</option>` + Object.entries(map).map(([k, v]) => `<option value="${k}" ${k === value ? 'selected' : ''}>${v}</option>`).join('');
const select = (label, name, map, value) => `<label>${label}<select name="${name}" required>${options(map, value)}</select></label>`;
const input = (label, name, value = '', attrs = 'maxlength="255"') => `<label>${label}<input name="${name}" value="${esc(value)}" required ${attrs}></label>`;
const actionRow = (a = {}) => `<div class="action">${input('Action', 'description', a.description)}${input('Échéance', 'echeance', a.echeance, 'type="date"')}</div>`;

async function drawFile() {
  const p = people.find(x => x.id === selected), box = $('file');
  if (!p) {
    box.innerHTML = `<h2>${people.length ? 'Choisir une personne' : 'Commencer ici'}</h2><p class="muted" style="margin-top:8px">${people.length
      ? 'Sa fiche s\'ouvre ici. Sur la carte, la glisser dans une autre zone change son évaluation.' : 'Ajouter la première partie prenante de ce projet.'}</p>`;
    return;
  }
  const feedbacks = await api('GET', `${BASE}/${p.id}/feedbacks`);
  if (selected !== p.id) return;
  const step = ([k, v]) => `<button class="step ${k === p.engagementActuel ? 'now' : ''} ${k === p.engagementSouhaite ? 'goal' : ''}" ${color(k)} data-level="${k}" ${k === p.engagementActuel ? 'aria-current="step"' : ''}><i>${k === p.engagementSouhaite ? '★' : ''}</i>${v}</button>`;
  box.innerHTML = `<div class="who ${p.resistanceCritique ? 'critical' : ''}">${face(p)}<div><h2>${esc(p.nom)}</h2><p class="muted">${L.role[p.role]}, ${L.type[p.type].toLowerCase()}<br>${esc(p.email)}</p></div></div>
    ${p.resistanceCritique ? '<p class="error">Résistance critique : réfractaire avec un pouvoir élevé. Le chef de projet a été prévenu.</p>' : ''}
    <p class="error" role="alert" hidden></p>
    <section><h3>Engagement</h3><div class="track">${Object.entries(L.engagement).map(step).join('')}</div>
      <p class="muted" style="font-size:.9rem">${p.engagementSouhaite ? '★ niveau souhaité. ' : ''}Cliquer sur un niveau pour le mettre à jour.</p></section>
    <section><h3>Pouvoir et Intérêt</h3><form data-form="evaluation"><div class="pair" style="margin-top:8px">${select('Pouvoir', 'pouvoir', L.level, p.pouvoir)}${select('Intérêt', 'interet', L.level, p.interet)}</div>
      <div class="row"><button class="plain">Enregistrer l'évaluation</button></div></form></section>
    <section><h3>Plan d'Engagement</h3>${p.strategie ? `<form data-form="plan-engagement"><div style="margin-top:8px">${select('Niveau souhaité', 'engagementSouhaite', L.engagement, p.engagementSouhaite)}</div>
      <div id="actions">${(p.actions.length ? p.actions : [{}]).map(actionRow).join('')}</div>
      <div class="row duo"><button class="plain">Enregistrer le plan</button><button type="button" class="plain" data-more>Ajouter une action</button></div></form>` : '<p class="muted">Évaluer d\'abord le pouvoir et l\'intérêt.</p>'}</section>
    <section><h3>Feedbacks Reçus</h3>${feedbacks.length ? `<ul>${feedbacks.map(f => `<li>${esc(f.commentaire)} <span class="muted">${day(f.donneLe)}</span></li>`).join('')}</ul>` : '<p class="muted">Aucun pour l\'instant.</p>'}</section>`;
}

async function drawMails() {
  const list = await api('GET', `/notifications?projetId=${PROJECT}`);
  $('count').textContent = list.length ? `(${list.length})` : '';
  $('mails').innerHTML = list.reverse().map(n => `<article class="mail"><strong>${esc(n.message)}</strong><span class="muted">${time(n.createdAt)}</span><span class="muted">À ${esc(n.email)}</span></article>`).join('')
    || '<p class="empty">Aucun email pour l\'instant. Ils partent automatiquement après certains événements.</p>';
}

async function drawOwn(stamped) {
  const box = $('own');
  if (!people.length) { box.innerHTML = '<p class="empty">Aucune partie prenante dans ce projet. L\'équipe projet doit d\'abord en ajouter une.</p>'; return; }
  if (!people.some(p => p.id === me)) me = people[0].id;
  const asked = me, t = await api('GET', `${BASE}/${me}/tableau-de-bord`);
  if (asked !== me) return;
  const a = t.avancement, next = a?.jalons.find(j => !j.atteint), waiting = (t.livrables ?? []).filter(l => !l.valide).length;
  box.innerHTML = `<div class="pick"><label for="me">Vous êtes</label><select id="me">${people.map(p => `<option value="${esc(p.id)}" ${p.id === me ? 'selected' : ''}>${esc(p.nom)} (${L.role[p.role].toLowerCase()})</option>`).join('')}</select></div>
    <section class="hero"><div><h2>Bonjour, ${esc(t.nom)}</h2><p>${a ? next ? `Prochaine étape du projet : ${esc(next.nom)}, le ${day(next.date)}.` : 'Toutes les étapes du projet sont atteintes.' : 'L\'avancement est momentanément indisponible. Le reste de la page fonctionne.'}
      ${t.peutValider && waiting ? `<br>${waiting} livrable${waiting > 1 ? 's attendent' : ' attend'} votre validation.` : ''}</p></div>
      ${a ? `<div class="ring"><svg viewBox="0 0 180 180" aria-hidden="true"><circle cx="90" cy="90" r="76" stroke="#ffffff22"/><circle class="bar" cx="90" cy="90" r="76" stroke-dasharray="478" stroke-dashoffset="${478 * (1 - a.pourcentage / 100)}"/></svg><div><span class="big">${a.pourcentage} %</span>réalisé</div></div>
      <ol class="road">${a.jalons.map(j => `<li class="${j.atteint ? 'done' : ''}">${esc(j.nom)}<small>${day(j.date)}${j.atteint ? ', atteint' : ''}</small></li>`).join('')}</ol>` : ''}</section>
    <p class="error" role="alert" hidden></p>
    <div class="space"><section><h2>Livrables</h2>${t.livrables === null ? '<p class="empty">Les livrables sont momentanément indisponibles.</p>'
      : !t.livrables.length ? '<p class="empty">Aucun livrable dans ce projet.</p>'
      : `${t.peutValider ? '' : '<p class="muted">Seul un client ou un sponsor peut les valider.</p>'}<div class="docs">${t.livrables.map(l => `<article class="doc"><h3>${esc(l.nom)}</h3>${l.valide
        ? `<span class="stamp ${l.id === stamped ? 'new' : ''}">Validé</span>` : t.peutValider ? `<button class="primary" data-validate="${esc(l.id)}">Valider</button>` : '<span class="muted">En attente</span>'}</article>`).join('')}</div>`}</section>
    <section><h2>Votre Avis</h2><form data-form="feedbacks"><label style="margin-top:14px">Que pensez-vous du projet ?<textarea name="texte" rows="3" maxlength="255" required></textarea></label><div class="row"><button class="primary">Envoyer à l'équipe</button></div></form>
      <ul style="margin-top:18px">${[...t.feedbacks].reverse().map(f => `<li class="say">${esc(f.commentaire)}<br><small class="muted">${day(f.donneLe)}</small></li>`).join('')}</ul></section></div>`;
}

async function refresh() {
  try {
    people = await api('GET', `${BASE}?projetId=${PROJECT}`);
  } catch (e) { people = []; say(e.message, true); }
  drawTeam();
  try { await (side === 'team' ? drawFile() : drawOwn()); } catch (e) { say(e.message, true); }
  try { await drawMails(); } catch { $('mails').innerHTML = '<p class="empty">Les emails sont indisponibles pour le moment.</p>'; $('count').textContent = ''; }
}
const later = () => setTimeout(() => drawMails().catch(() => {}), 2500);

async function save(method, path, body, text) {
  await api(method, `${BASE}/${path}`, body);
  say(text);
  await refresh();
  later();
}

function fail(err) {
  const box = document.querySelector(`#${$('dialog').open ? 'dialog' : side === 'team' ? 'file' : 'own'} [role=alert]`);
  if (!box) return say(err.message, true);
  say('');
  box.textContent = err.message;
  box.hidden = false;
  box.scrollIntoView({ block: 'nearest' });
}

const press = (group, chosen) => group.forEach(b => b.setAttribute('aria-pressed', b === chosen));

document.addEventListener('click', async e => {
  const b = e.target.closest('button');
  if (!b) return;
  const d = b.dataset;
  try {
    if (d.open) {
      selected = d.open;
      say('');
      drawTeam();
      await drawFile();
      if (matchMedia('(max-width:980px)').matches) $('file').scrollIntoView({ block: 'start' });
      $('file').focus({ preventScroll: true });
    } else if (d.level) await save('PUT', `${selected}/engagement`, { niveau: d.level }, 'Engagement mis à jour');
    else if (d.validate) {
      b.disabled = true;
      try { await api('PUT', `${BASE}/${me}/livrables/${d.validate}/validation`); } catch (err) { b.disabled = false; throw err; }
      say('Livrable validé');
      await drawOwn(d.validate);
    } else if (d.side) {
      side = d.side;
      press([...document.querySelectorAll('[data-side]')], b);
      $('team').hidden = side !== 'team';
      $('own').hidden = side !== 'own';
      say('');
      await refresh();
    } else if (d.tab) {
      press([...document.querySelectorAll('[data-tab]')], b);
      for (const t of ['map', 'list', 'mails']) $(t).hidden = t !== d.tab;
      if (d.tab === 'mails') await drawMails();
    } else if ('more' in d) $('actions').insertAdjacentHTML('beforeend', actionRow());
    else if ('close' in d) $('dialog').close();
    else if (b.id === 'add') {
      $('dialog').innerHTML = `<h2 id="title">Nouvelle Partie Prenante</h2><p class="error" role="alert" hidden></p><form data-form="add">${input('Nom', 'nom', '', 'maxlength="100"')}${input('Email', 'email', '', 'type="email" maxlength="200"')}
        <div class="pair">${select('Type', 'type', L.type)}${select('Rôle', 'role', L.role)}</div><div class="row"><button class="primary">Ajouter</button><button type="button" data-close>Annuler</button></div></form>`;
      $('dialog').showModal();
    }
  } catch (err) { fail(err); }
});

document.addEventListener('submit', async e => {
  e.preventDefault();
  const f = e.target, kind = f.dataset.form, data = Object.fromEntries(new FormData(f)), button = f.querySelector('button:not([type=button])');
  button.disabled = true;
  try {
    if (kind === 'add') {
      const p = await api('POST', BASE, { ...data, projetId: PROJECT });
      $('dialog').close();
      selected = p.id;
      say(`${p.nom} figure maintenant dans le registre`);
      await refresh();
      later();
    } else if (kind === 'feedbacks') await save('POST', `${me}/feedbacks`, data, 'Merci, votre avis est transmis au chef de projet');
    else if (kind === 'evaluation') await save('PUT', `${selected}/evaluation`, data, 'Évaluation enregistrée');
    else await save('PUT', `${selected}/plan-engagement`, { engagementSouhaite: data.engagementSouhaite,
      actions: [...f.querySelectorAll('.action')].map(r => ({ description: r.querySelector('[name=description]').value, echeance: r.querySelector('[name=echeance]').value })) }, 'Plan enregistré');
  } catch (err) { fail(err); } finally { button.disabled = false; }
});

document.addEventListener('change', e => {
  if (e.target.id === 'me') { me = e.target.value; say(''); drawOwn().catch(fail); }
});
$('search').addEventListener('input', drawRows);

const zoneOf = e => e.target.closest?.('[data-zone]');
document.addEventListener('dragstart', e => { const p = e.target.closest?.('.person'); if (p) e.dataTransfer.setData('text/plain', p.dataset.open); });
document.addEventListener('dragover', e => { const z = zoneOf(e); document.querySelectorAll('.over').forEach(x => x !== z && x.classList.remove('over')); if (z) { e.preventDefault(); z.classList.add('over'); } });
document.addEventListener('dragend', () => document.querySelectorAll('.over').forEach(x => x.classList.remove('over')));
document.addEventListener('drop', async e => {
  const z = zoneOf(e), id = e.dataTransfer.getData('text/plain'), p = people.find(x => x.id === id);
  if (!z) return;
  e.preventDefault();
  z.classList.remove('over');
  if (!p || p.strategie === z.dataset.zone) return;
  selected = id;
  try { await save('PUT', `${id}/evaluation`, ZONES[z.dataset.zone], `${p.nom} : ${L.strategy[z.dataset.zone].toLowerCase()}`); } catch (err) { say(err.message, true); }
});

refresh();
