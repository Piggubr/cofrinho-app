import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import { AuthFalso } from '../../testing/auth-falso';
import { enfeitesDe } from './enfeites';
import { Temas } from './tema';

/** Enfeites de fim de ano: a data do aparelho diz o que vale (D-208). */
describe('enfeitesDe', () => {
  const casos: [Date, boolean, boolean, boolean, number | null][] = [
    // data, neve e gorro, chapeu, confete, ano da meta
    [new Date(2026, 10, 30), false, false, false, null],
    [new Date(2026, 11, 1), true, false, false, null],
    [new Date(2026, 11, 26), true, false, false, null],
    [new Date(2026, 11, 27), false, true, false, 2027],
    [new Date(2026, 11, 31), false, true, false, 2027],
    [new Date(2027, 0, 1), false, true, true, 2027],
    [new Date(2027, 0, 6), false, true, true, 2027],
    [new Date(2027, 0, 7), false, false, false, 2027],
    [new Date(2027, 0, 31), false, false, false, 2027],
    [new Date(2027, 1, 1), false, false, false, null],
  ];

  it.each(casos)('em %s', (data, natal, chapeu, confete, anoDaMeta) => {
    expect(enfeitesDe(data)).toEqual({ neve: natal, gorro: natal, chapeu, confete, anoDaMeta });
  });
});

describe('Temas.enfeites', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: new AuthFalso() }] });
  });

  afterEach(() => localStorage.removeItem('piggu_enfeites'));

  it('vem ligado e desligar fica salvo no aparelho', () => {
    const temas = TestBed.inject(Temas);
    expect(temas.enfeites()).toBe(true);

    temas.escolherEnfeites(false);

    expect(temas.enfeites()).toBe(false);
    expect(localStorage.getItem('piggu_enfeites')).toBe('0');
  });
});
