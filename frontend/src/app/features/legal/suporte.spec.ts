import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { CONTATO_PRIVACIDADE } from '../../core/privacidade/aviso';
import { Suporte } from './suporte';

/** A página de suporte abre sem login: é a URL de suporte pedida pela App Store. */
describe('Suporte', () => {
  it('mostra o e-mail de contato como link', () => {
    TestBed.configureTestingModule({ imports: [Suporte], providers: [provideRouter([])] });
    const tela = TestBed.createComponent(Suporte);
    tela.detectChanges();
    const pagina = tela.nativeElement as HTMLElement;

    expect(pagina.textContent).toContain('Suporte do Piggu');
    const email = pagina.querySelector<HTMLAnchorElement>('a[href^="mailto:"]');
    expect(email?.getAttribute('href')).toBe(`mailto:${CONTATO_PRIVACIDADE}`);
  });
});
