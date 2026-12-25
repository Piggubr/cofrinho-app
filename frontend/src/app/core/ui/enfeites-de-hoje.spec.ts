import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import { AuthFalso } from '../../testing/auth-falso';
import { EnfeitesDeHoje } from './enfeites-de-hoje';
import { Temas } from './tema';

/** O que aparece hoje: a data, a chave do Perfil, o movimento reduzido e o que ja foi visto. */
describe('EnfeitesDeHoje', () => {
  function abrirEm(data: Date): EnfeitesDeHoje {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(data);
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: new AuthFalso() }] });
    return TestBed.inject(EnfeitesDeHoje);
  }

  afterEach(() => {
    vi.useRealTimers();
    for (const chave of ['piggu_enfeites', 'piggu_confete_ano', 'piggu_meta_ano_fechado']) {
      localStorage.removeItem(chave);
    }
  });

  it('no Natal mostra neve e gorro; desligar a chave some com tudo na hora', () => {
    const enfeites = abrirEm(new Date(2026, 11, 10));
    expect(enfeites.neve()).toBe(true);
    expect(enfeites.chapeu()).toBe('gorro');

    TestBed.inject(Temas).escolherEnfeites(false);

    expect(enfeites.neve()).toBe(false);
    expect(enfeites.chapeu()).toBeNull();
  });

  it('o confete sai uma vez por ano', () => {
    expect(abrirEm(new Date(2027, 0, 1)).usarConfete()).toBe(true);
    expect(TestBed.inject(EnfeitesDeHoje).usarConfete()).toBe(false);
    expect(localStorage.getItem('piggu_confete_ano')).toBe('2027');
  });

  it('o cartao da meta fecha e continua fechado em janeiro', () => {
    const enfeites = abrirEm(new Date(2026, 11, 28));
    expect(enfeites.chapeu()).toBe('festa');
    expect(enfeites.anoDaMeta()).toBe(2027);

    enfeites.fecharMeta();

    expect(enfeites.anoDaMeta()).toBeNull();
    expect(localStorage.getItem('piggu_meta_ano_fechado')).toBe('2027');
  });

  it('voltar a aba no dia 1/1 troca o gorro pelo chapeu e solta o confete', () => {
    const enfeites = abrirEm(new Date(2026, 11, 26, 23, 0));
    expect(enfeites.chapeu()).toBe('gorro');
    expect(enfeites.confete()).toBe(false);

    vi.setSystemTime(new Date(2027, 0, 1, 9, 0));
    document.dispatchEvent(new Event('visibilitychange'));

    expect(enfeites.chapeu()).toBe('festa');
    expect(enfeites.neve()).toBe(false);
    expect(enfeites.confete()).toBe(true);
  });

  it('o confete volta no ano seguinte e o cartao fechado em dezembro segue fechado em janeiro', () => {
    localStorage.setItem('piggu_confete_ano', '2027');
    localStorage.setItem('piggu_meta_ano_fechado', '2027');
    const enfeites = abrirEm(new Date(2027, 0, 15));
    expect(enfeites.anoDaMeta()).toBeNull();
    vi.setSystemTime(new Date(2028, 0, 2));
    expect(enfeites.usarConfete()).toBe(true);
  });

  it('com a chave desligada o cartao nao aparece', () => {
    localStorage.setItem('piggu_enfeites', '0');
    expect(abrirEm(new Date(2027, 0, 15)).anoDaMeta()).toBeNull();
  });
});
