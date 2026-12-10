import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from './core/auth.service';
import { Profile, DiscoveryApiService, ProfileApiService } from './core/api.services';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly profileApi = inject(ProfileApiService);
  private readonly discoveryApi = inject(DiscoveryApiService);

  protected readonly profiles = signal<Profile[]>([]);
  protected readonly filter = signal('all');
  protected readonly search = signal('');
  protected readonly likedIds = signal(new Set<string>());
  protected readonly dismissedIds = signal(new Set<string>());
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly notice = signal('');
  protected readonly authMode = signal<'signin' | 'signup'>('signin');
  protected readonly authBusy = signal(false);
  protected readonly authError = signal('');
  protected email = '';
  protected password = '';
  protected confirmPassword = '';
  protected displayName = '';

  protected readonly visibleProfiles = computed(() => {
    const query = this.search().trim().toLowerCase();
    return this.profiles().filter((profile) => {
      const matchesFilter =
        this.filter() === 'online'
          ? profile.online
          : this.filter() === 'nearby'
            ? profile.distance <= 25
            : true;
      const matchesSearch =
        !query ||
        [profile.name, profile.city, profile.occupation, ...profile.interests]
          .join(' ')
          .toLowerCase()
          .includes(query);
      return matchesFilter && matchesSearch && !this.dismissedIds().has(profile.id);
    });
  });

  constructor() {
    if (this.auth.account()) {
      this.loadProfiles();
      this.loadLikes();
    }
  }

  protected submitAuth(event: Event): void {
    event.preventDefault();
    if (this.authBusy()) return;
    this.authError.set('');
    const email = this.email.trim();
    if (this.authMode() === 'signup') {
      if (this.password !== this.confirmPassword) {
        this.authError.set('Those passwords do not match.');
        return;
      }
      if (this.password.length < 12) {
        this.authError.set('Use a passphrase with at least 12 characters.');
        return;
      }
    }

    this.authBusy.set(true);
    const request = this.authMode() === 'signup'
      ? this.auth.signUp(email, this.password, this.displayName.trim())
      : this.auth.signIn(email, this.password);
    request.subscribe({
      next: () => {
        this.authBusy.set(false);
        this.password = '';
        this.confirmPassword = '';
        this.loadProfiles();
        this.loadLikes();
      },
      error: (error: unknown) => {
        this.authBusy.set(false);
        this.authError.set(this.authErrorMessage(error));
      },
    });
  }

  protected setAuthMode(mode: 'signin' | 'signup'): void {
    this.authMode.set(mode);
    this.authError.set('');
    this.password = '';
    this.confirmPassword = '';
  }

  protected signOut(): void {
    this.auth.signOut().subscribe(() => {
      this.profiles.set([]);
      this.likedIds.set(new Set<string>());
      this.dismissedIds.set(new Set<string>());
      this.error.set('');
    });
  }

  protected loadProfiles(): void {
    this.loading.set(true);
    this.error.set('');
    this.profileApi.getProfiles().subscribe({
      next: (profiles) => {
        this.profiles.set(profiles);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(
          'We couldn’t reach the profiles service. Check that the backend is running, then try again.',
        );
        this.loading.set(false);
      },
    });
  }

  private loadLikes(): void {
    this.discoveryApi.getMatches().subscribe({
      next: (summary) => this.likedIds.set(new Set(summary.profileIds)),
      error: () => this.showNotice('Your saved likes couldn’t be loaded.'),
    });
  }

  protected updateSearch(event: Event): void {
    this.search.set((event.target as HTMLInputElement).value);
  }

  protected setFilter(filter: string): void {
    this.filter.set(filter);
  }

  protected like(profile: Profile): void {
    this.discoveryApi.like(profile.id).subscribe({
      next: () => {
        this.likedIds.update((ids) => new Set(ids).add(profile.id));
        this.showNotice(`You liked ${profile.name}. Fingers crossed!`);
      },
      error: () => {
        this.showNotice('Your like couldn’t be sent. Please try again.');
      },
    });
  }

  protected pass(profile: Profile): void {
    this.dismissedIds.update((ids) => new Set(ids).add(profile.id));
  }

  protected isLiked(profileId: string): boolean {
    return this.likedIds().has(profileId);
  }

  protected showNotice(message: string): void {
    this.notice.set(message);
    window.setTimeout(() => this.notice.set(''), 3200);
  }

  private authErrorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 401) return 'That email and password combination was not recognized.';
      if (error.status === 409) return 'An account already uses that email. Try signing in.';
      if (error.status === 429) return 'Too many attempts. Wait a little while, then try again.';
      if (error.status === 0) return 'We couldn’t reach Mingled. Check that the backend is running.';
    }
    return 'We couldn’t complete that request. Please try again.';
  }
}
