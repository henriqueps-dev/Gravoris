import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { AdminCliente, AdminPedido, AdminProduto, AdminResumo } from '../models/api';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly baseUrl = `${API_BASE_URL}/admin`;

  private get headers(): HttpHeaders {
    return new HttpHeaders({ Authorization: `Bearer ${this.auth.getToken() ?? ''}` });
  }

  resumo(): Promise<AdminResumo> {
    return firstValueFrom(this.http.get<AdminResumo>(`${this.baseUrl}/resumo`, { headers: this.headers }));
  }

  clientes(): Promise<AdminCliente[]> {
    return firstValueFrom(this.http.get<AdminCliente[]>(`${this.baseUrl}/clientes`, { headers: this.headers }));
  }

  alterarAtivo(id: number, valor: boolean): Promise<void> {
    return firstValueFrom(
      this.http.patch<void>(`${this.baseUrl}/clientes/${id}/ativo`, null, {
        headers: this.headers,
        params: { valor }
      })
    );
  }

  pedidos(): Promise<AdminPedido[]> {
    return firstValueFrom(this.http.get<AdminPedido[]>(`${this.baseUrl}/pedidos`, { headers: this.headers }));
  }

  atualizarStatus(id: number, status: string): Promise<AdminPedido> {
    return firstValueFrom(
      this.http.patch<AdminPedido>(`${this.baseUrl}/pedidos/${id}/status`, { status }, { headers: this.headers })
    );
  }

  produtos(): Promise<AdminProduto[]> {
    return firstValueFrom(this.http.get<AdminProduto[]>(`${this.baseUrl}/produtos`, { headers: this.headers }));
  }

  atualizarProduto(
    id: number,
    changes: Partial<Pick<AdminProduto, 'price' | 'stock' | 'ativo'>>
  ): Promise<AdminProduto> {
    return firstValueFrom(
      this.http.patch<AdminProduto>(`${this.baseUrl}/produtos/${id}`, changes, { headers: this.headers })
    );
  }
}
