import { TestBed } from '@angular/core/testing';
import { AuthService } from '../../core/auth/auth.service';
import { AuthFalso } from '../../testing/auth-falso';
import { MetaDoAno } from './meta-do-ano';

/** Cartao "Meta para AAAA" no Painel, de 27/12 a 31/1 (D-208). */
describe('MetaDoAno', () => {
  function abrirEm(data: Date) {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(data);
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: new AuthFalso() }] });
    const fixture = TestBed.createComponent(MetaDoAno);
    fixture.detectChanges();
    return fixture;
  }

  afterEach(() => {
    vi.useRealTimers();
    localStorage.removeItem('piggu_meta_ano_fechado');
  });

  it('aparece no fim de dezembro com o ano que vem e some ao fechar', () => {
    const fixture = abrirEm(new Date(2026, 11, 27));
    const tela: HTMLElement = fixture.nativeElement;
    expect(tela.textContent).toContain('Meta para 2027');

    tela.querySelector<HTMLButtonElement>('button[aria-label="Fechar"]')!.click();
    fixture.detectChanges();

    expect(tela.textContent).not.toContain('Meta para 2027');
  });

  it('nao aparece em fevereiro', () => {
    expect(abrirEm(new Date(2027, 1, 1)).nativeElement.textContent).not.toContain('Meta para');
  });
});
