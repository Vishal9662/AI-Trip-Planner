import { CommonModule } from '@angular/common';
import { Component, HostListener, signal } from '@angular/core';

const STORAGE_KEY = 'wander_wallet_demo_v1';

type WalletState = {
  balance: number;
  currency: string;
};

function loadWallet(): WalletState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return { balance: 2500, currency: 'INR' };
    const parsed = JSON.parse(raw) as Partial<WalletState>;
    const balance = typeof parsed.balance === 'number' ? parsed.balance : 2500;
    const currency = typeof parsed.currency === 'string' ? parsed.currency : 'INR';
    return { balance, currency };
  } catch {
    return { balance: 2500, currency: 'INR' };
  }
}

function saveWallet(state: WalletState) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // ignore storage errors for demo
  }
}

@Component({
  selector: 'app-wallet-widget',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="wallet" [class.open]="open()">
      <button type="button" class="wallet-chip" (click)="toggle()">
        <span class="wallet-icon" aria-hidden="true">👛</span>
        <span class="wallet-label">Wallet</span>
        <span class="wallet-balance">{{ formatMoney(balance(), currency()) }}</span>
        <span class="wallet-caret" aria-hidden="true">▾</span>
      </button>

      <div class="wallet-popover" *ngIf="open()">
        <div class="wallet-popover-inner">
          <div class="wallet-title">
            <div class="wallet-title-left">
              <div class="wallet-title-name">Wallet</div>
            </div>
            <button type="button" class="wallet-close" (click)="open.set(false)" aria-label="Close">✕</button>
          </div>

          <div class="wallet-amount">
            <div class="wallet-amount-label">Available</div>
            <div class="wallet-amount-value">{{ formatMoney(balance(), currency()) }}</div>
          </div>

          <div class="wallet-actions">
            <button type="button" class="wallet-btn primary" (click)="addDummyFunds(500)">
              + Add 500
            </button>
            <button type="button" class="wallet-btn" (click)="addDummyFunds(2000)">
              + Add 2,000
            </button>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .wallet {
      position: relative;
      display: inline-flex;
      align-items: center;
    }

    .wallet-chip {
      display: inline-flex;
      align-items: center;
      gap: 0.55rem;
      padding: 0.55rem 0.8rem;
      border-radius: 999px;
      border: 1px solid rgba(148, 163, 184, 0.45);
      background: rgba(255, 255, 255, 0.7);
      backdrop-filter: blur(14px);
      -webkit-backdrop-filter: blur(14px);
      box-shadow: 0 14px 28px rgba(15, 23, 42, 0.12);
      cursor: pointer;
      transition: transform 0.15s ease, box-shadow 0.2s ease, border-color 0.2s ease;
      color: var(--color-text);
      font-weight: 700;
    }

    .wallet-chip:hover {
      transform: translateY(-1px);
      box-shadow: 0 18px 40px rgba(15, 23, 42, 0.16);
      border-color: rgba(14, 165, 233, 0.55);
    }

    .wallet-icon {
      width: 28px;
      height: 28px;
      border-radius: 999px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      background: rgba(14, 165, 233, 0.12);
      border: 1px solid rgba(14, 165, 233, 0.22);
    }

    .wallet-label {
      font-size: 0.86rem;
      color: var(--color-text-muted);
      font-weight: 800;
      text-transform: uppercase;
      letter-spacing: 0.12em;
      display: none;
    }

    .wallet-balance {
      font-size: 0.95rem;
      color: var(--color-primary-dark);
      font-weight: 800;
      letter-spacing: -0.02em;
      white-space: nowrap;
    }

    .wallet-caret {
      color: var(--color-text-muted);
      font-size: 0.9rem;
      margin-left: 0.05rem;
    }

    .wallet-popover {
      position: absolute;
      right: 0;
      top: calc(100% + 0.65rem);
      width: min(360px, calc(100vw - 2rem));
      z-index: 50;
      animation: pop 0.16s ease-out;
    }

    .wallet-popover-inner {
      border-radius: 18px;
      border: 1px solid rgba(148, 163, 184, 0.45);
      background: rgba(255, 255, 255, 0.9);
      backdrop-filter: blur(18px);
      -webkit-backdrop-filter: blur(18px);
      box-shadow: 0 30px 80px rgba(15, 23, 42, 0.22);
      padding: 1rem;
      overflow: hidden;
    }

    .wallet-title {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      gap: 0.75rem;
      margin-bottom: 0.85rem;
    }

    .wallet-title-name {
      font-weight: 900;
      letter-spacing: -0.02em;
      color: var(--color-text);
    }

    .wallet-title-sub {
      font-size: 0.82rem;
      color: var(--color-text-muted);
      font-weight: 600;
      margin-top: 0.2rem;
    }

    .wallet-close {
      border: none;
      background: transparent;
      cursor: pointer;
      color: var(--color-text-muted);
      font-size: 0.95rem;
      padding: 0.25rem 0.35rem;
      border-radius: 10px;
    }

    .wallet-close:hover {
      background: rgba(15, 23, 42, 0.06);
      color: var(--color-text);
    }

    .wallet-amount {
      border-radius: 16px;
      border: 1px solid rgba(148, 163, 184, 0.35);
      background: linear-gradient(135deg, rgba(186, 230, 253, 0.65), rgba(187, 247, 208, 0.55));
      padding: 0.9rem;
      margin-bottom: 0.9rem;
    }

    .wallet-amount-label {
      font-size: 0.78rem;
      font-weight: 800;
      text-transform: uppercase;
      letter-spacing: 0.14em;
      color: rgba(15, 23, 42, 0.7);
    }

    .wallet-amount-value {
      margin-top: 0.25rem;
      font-size: 1.5rem;
      font-weight: 900;
      letter-spacing: -0.04em;
      color: rgba(2, 132, 199, 1);
    }

    .wallet-actions {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 0.6rem;
      margin-bottom: 0.75rem;
    }

    .wallet-btn {
      padding: 0.7rem 0.85rem;
      border-radius: 14px;
      border: 1px solid rgba(148, 163, 184, 0.5);
      background: rgba(255, 255, 255, 0.8);
      cursor: pointer;
      font-weight: 800;
      color: var(--color-text);
      transition: transform 0.15s ease, box-shadow 0.2s ease, border-color 0.2s ease;
      box-shadow: 0 12px 24px rgba(15, 23, 42, 0.08);
    }

    .wallet-btn:hover {
      transform: translateY(-1px);
      box-shadow: 0 18px 36px rgba(15, 23, 42, 0.12);
      border-color: rgba(14, 165, 233, 0.55);
    }

    .wallet-btn.primary {
      border-color: transparent;
      color: #f9fafb;
      background: linear-gradient(135deg, var(--color-primary-dark), var(--color-primary));
      box-shadow: 0 18px 36px rgba(14, 165, 233, 0.28);
    }

    .wallet-note {
      font-size: 0.82rem;
      color: var(--color-text-muted);
      font-weight: 600;
      line-height: 1.4;
    }

    @keyframes pop {
      from { opacity: 0; transform: translateY(-6px) scale(0.98); }
      to { opacity: 1; transform: translateY(0) scale(1); }
    }

    @media (min-width: 980px) {
      .wallet-label {
        display: inline;
      }
    }
  `]
})
export class WalletWidgetComponent {
  open = signal(false);
  balance = signal(loadWallet().balance);
  currency = signal(loadWallet().currency);

  toggle() {
    this.open.update(v => !v);
  }

  addDummyFunds(amount: number) {
    const next = Math.max(0, this.balance() + amount);
    this.balance.set(next);
    saveWallet({ balance: next, currency: this.currency() });
  }

  formatMoney(amount: number, currency: string) {
    try {
      return new Intl.NumberFormat(undefined, { style: 'currency', currency }).format(amount);
    } catch {
      return `${amount} ${currency}`;
    }
  }

  @HostListener('document:keydown.escape')
  onEscape() {
    this.open.set(false);
  }

  @HostListener('document:click', ['$event'])
  onDocClick(evt: MouseEvent) {
    if (!this.open()) return;
    const target = evt.target as HTMLElement | null;
    if (!target) return;
    const root = target.closest?.('app-wallet-widget');
    if (!root) this.open.set(false);
  }
}

