import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CONTATO_PRIVACIDADE } from '../../core/privacidade/aviso';

/** Suporte: aberta, sem login, para a URL de suporte pedida pela App Store. */
@Component({
  selector: 'app-suporte',
  imports: [RouterLink],
  templateUrl: './suporte.html',
  styleUrl: './legal.scss',
})
export class Suporte {
  protected readonly contato = CONTATO_PRIVACIDADE;
}
