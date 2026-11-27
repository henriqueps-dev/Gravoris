import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AdminService } from '../../core/services/admin.service';
import { AuthService } from '../../core/services/auth.service';
import { ToastService } from '../../core/services/toast.service';
import { AdminCliente, AdminPedido, AdminProduto, AdminResumo } from '../../core/models/api';
import { formatPrice } from '../../core/utils/format';
import { SiteHeaderComponent } from '../../shared/components/site-header/site-header.component';

type Secao = 'resumo' | 'pedidos' | 'clientes' | 'produtos';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [FormsModule, SiteHeaderComponent],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly admin = inject(AdminService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  protected readonly formatPrice = formatPrice;
  protected readonly statusOptions = ['PENDENTE', 'CONFIRMADO', 'ENTREGUE', 'CANCELADO'];

  secao = signal<Secao>('resumo');
  loading = signal(false);

  resumo = signal<AdminResumo | null>(null);
  pedidos = signal<AdminPedido[]>([]);
  clientes = signal<AdminCliente[]>([]);
  produtos = signal<AdminProduto[]>([]);

  filtroProduto = signal('');
  readonly produtosFiltrados = computed(() => {
    const q = this.filtroProduto().trim().toLowerCase();
    if (!q) return this.produtos();
    return this.produtos().filter((p) => `${p.brand} ${p.name}`.toLowerCase().includes(q));
  });

  async ngOnInit(): Promise<void> {
    await this.carregar('resumo');
  }

  async carregar(secao: Secao): Promise<void> {
    this.secao.set(secao);
    this.loading.set(true);
    try {
      switch (secao) {
        case 'resumo':
          this.resumo.set(await this.admin.resumo());
          break;
        case 'pedidos':
          this.pedidos.set(await this.admin.pedidos());
          break;
        case 'clientes':
          this.clientes.set(await this.admin.clientes());
          break;
        case 'produtos':
          this.produtos.set(await this.admin.produtos());
          break;
      }
    } catch (error) {
      this.tratarErro(error, 'Não foi possível carregar os dados');
    } finally {
      this.loading.set(false);
    }
  }

  async mudarStatus(pedido: AdminPedido, status: string): Promise<void> {
    if (status === pedido.status) return;
    try {
      const atualizado = await this.admin.atualizarStatus(pedido.id, status);
      this.pedidos.update((lista) => lista.map((p) => (p.id === atualizado.id ? atualizado : p)));
      this.toast.success(`Pedido #${pedido.id} agora está ${status.toLowerCase()}`);
    } catch (error) {
      this.tratarErro(error, 'Não foi possível alterar o status');
      this.pedidos.set([...this.pedidos()]);
    }
  }

  async alternarCliente(cliente: AdminCliente): Promise<void> {
    try {
      await this.admin.alterarAtivo(cliente.id, !cliente.ativo);
      this.clientes.update((lista) =>
        lista.map((c) => (c.id === cliente.id ? { ...c, ativo: !c.ativo } : c))
      );
    } catch (error) {
      this.tratarErro(error, 'Não foi possível alterar o cliente');
    }
  }

  async salvarProduto(produto: AdminProduto, campo: 'price' | 'stock', valor: number | string): Promise<void> {
    const numero = Number(valor);
    if (!Number.isFinite(numero) || numero < 0 || numero === produto[campo]) return;
    await this.atualizarProduto(produto, { [campo]: numero });
  }

  async alternarProduto(produto: AdminProduto): Promise<void> {
    await this.atualizarProduto(produto, { ativo: !produto.ativo });
  }

  private async atualizarProduto(
    produto: AdminProduto,
    changes: Partial<Pick<AdminProduto, 'price' | 'stock' | 'ativo'>>
  ): Promise<void> {
    try {
      const atualizado = await this.admin.atualizarProduto(produto.id, changes);
      this.produtos.update((lista) => lista.map((p) => (p.id === atualizado.id ? atualizado : p)));
      this.toast.success(`${produto.name} atualizado`);
    } catch (error) {
      this.tratarErro(error, 'Não foi possível atualizar o produto');
    }
  }

  formatDate(value: string): string {
    const date = new Date(value);
    return Number.isNaN(date.getTime())
      ? value
      : date.toLocaleString('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  }

  private tratarErro(error: unknown, fallback: string): void {
    if (error instanceof HttpErrorResponse && (error.status === 401 || error.status === 403)) {
      // Token expirou ou o backend reiniciou: força novo login.
      this.toast.error('Sua sessão de administrador expirou. Entre novamente.');
      this.auth.logout();
      void this.router.navigate(['/login'], { queryParams: { returnUrl: '/admin' } });
      return;
    }
    const msg = error instanceof HttpErrorResponse ? error.error?.error : null;
    this.toast.error(msg || fallback);
  }
}
