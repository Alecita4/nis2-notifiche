"""
Estrae la Tassonomia Cyber ACN (TC-ACN v2.0) dal testo del PDF ufficiale
e produce il CSV usato dall'applicazione.

Uso:
  1) pdftotext -layout TC-ACN_v2.0.pdf tc.txt
  2) python estrai_tassonomia.py tc.txt tc-acn_v2.0.csv
"""
import csv
import re
import sys
from collections import Counter

MACRO = re.compile(r'^\s*3\.\d ([A-Z ]+) \(([A-Z]{2})\)\s*$')
PREDICATO = re.compile(r'^\s*3\.\d\.\d+ Predicato: (.+) \(([A-Z]{2})\)\s*$')
VALORE = re.compile(r'^\s*3\.\d\.\d+\.\d+ (.+) \(([A-Z]{2}):([A-Z]{2})_([A-Za-z0-9_-]+)\)\s*$')
SOTTOPREDICATO = re.compile(r'^\s*Il sotto-predicato (.+?) (identifica|racchiude)')
RUMORE = re.compile(r'^\s*(La Tassonomia Cyber dell’ACN\s+\d+|Figura \d+:.*)\s*$')


def pulisci(testo):
    return re.sub(r'\s+', ' ', testo).strip()


def main(file_testo, file_csv):
    righe_pdf = open(file_testo, encoding='utf-8').read().splitlines()
    # l'appendice contiene solo immagini: ci fermiamo prima
    fine = max(i for i, r in enumerate(righe_pdf) if r.strip() == 'APPENDICE')
    righe_pdf = righe_pdf[:fine]

    voci, corrente, testo, tipo = [], None, [], None
    macro_corrente = None

    def chiudi_voce():
        if corrente is None:
            return
        descr = pulisci(' '.join(testo))
        if tipo == 'PREDICATO':
            descr = re.split(r' (I valori associati|Vista la numerosità|I sotto-predicati associati)', descr)[0]
        if tipo == 'MACRO':
            descr = ''
        corrente['descrizione'] = descr

    for riga in righe_pdf:
        if RUMORE.match(riga):
            continue
        if m := MACRO.match(riga):
            chiudi_voce(); testo, tipo = [], 'MACRO'
            macro_corrente = m.group(2)
            corrente = dict(livello='MACRO', codice=macro_corrente, nome=m.group(1).title(), codice_padre='')
        elif m := PREDICATO.match(riga):
            chiudi_voce(); testo, tipo = [], 'PREDICATO'
            corrente = dict(livello='PREDICATO', codice=f'{macro_corrente}:{m.group(2)}',
                            nome=m.group(1).strip(), codice_padre=macro_corrente)
        elif m := SOTTOPREDICATO.match(riga):
            chiudi_voce(); testo, tipo = [riga.strip()], 'SOTTOPREDICATO'
            # il codice non è nel documento: verrà ricavato dal primo valore che segue
            corrente = dict(livello='SOTTOPREDICATO', codice=None, nome=m.group(1).strip(), codice_padre='AC:IN')
        elif m := VALORE.match(riga):
            chiudi_voce(); testo, tipo = [], 'VALORE'
            macro, pred, resto = m.group(2), m.group(3), m.group(4)
            padre = f'{macro}:{pred}'
            if padre == 'AC:IN':
                padre = 'AC:IN_' + '_'.join(resto.split('_')[:-1])
                sotto = [v for v in voci if v['livello'] == 'SOTTOPREDICATO'][-1]
                if sotto['codice'] is None:
                    sotto['codice'] = padre
                assert sotto['codice'] == padre, (sotto, padre)
            corrente = dict(livello='VALORE', codice=f'{macro}:{pred}_{resto}',
                            nome=m.group(1).strip(), codice_padre=padre)
        else:
            if corrente is not None and riga.strip():
                testo.append(riga.strip())
            continue
        voci.append(corrente)
    chiudi_voce()

    # controlli
    codici = [v['codice'] for v in voci]
    assert None not in codici and len(codici) == len(set(codici)), 'codici mancanti o duplicati'
    assert all(v['codice_padre'] in ('', *codici) for v in voci), 'padre inesistente'

    ordine = {'MACRO': 0, 'PREDICATO': 1, 'SOTTOPREDICATO': 2, 'VALORE': 3}
    voci.sort(key=lambda v: ordine[v['livello']])  # i padri prima dei figli
    with open(file_csv, 'w', encoding='utf-8-sig', newline='') as f:
        w = csv.DictWriter(f, fieldnames=['livello', 'codice', 'nome', 'codice_padre', 'descrizione'], delimiter=';')
        w.writeheader()
        w.writerows(voci)
    print(Counter(v['livello'] for v in voci))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])