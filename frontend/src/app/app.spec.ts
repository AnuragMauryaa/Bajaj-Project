import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { App } from './app';
import {
  DiscoveryApiService,
  Profile,
  ProfileApiService,
} from './core/api.services';

const sampleProfiles: Profile[] = [
  {
    id: 'maya',
    name: 'Maya',
    age: 28,
    city: 'Brooklyn, NY',
    occupation: 'Designer',
    bio: 'A creative spirit who loves slow mornings.',
    imageUrl: 'https://example.com/maya.jpg',
    interests: ['Art', 'Coffee'],
    distance: 3,
    online: true,
    verified: true,
    compatibility: 96,
  },
  {
    id: 'leo',
    name: 'Leo',
    age: 30,
    city: 'Queens, NY',
    occupation: 'Chef',
    bio: 'Finding new places to hike and eat.',
    imageUrl: 'https://example.com/leo.jpg',
    interests: ['Hiking', 'Cooking'],
    distance: 12,
    online: false,
    verified: false,
    compatibility: 89,
  },
];

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        {
          provide: ProfileApiService,
          useValue: { getProfiles: () => of(sampleProfiles) },
        },
        {
          provide: DiscoveryApiService,
          useValue: {
            like: () => of({ liked: true }),
            getMatches: () => of({ likedCount: 0, profileIds: [] }),
          },
        },
      ],
    })
      .compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the discovery experience', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('A little less swipe');
    expect(compiled.querySelector('.profile-menu-name')?.textContent).toBe(
      'Anurag Maurya',
    );
  });

  it('filters the discovery list to people who are online', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    fixture.detectChanges();

    const onlineFilter = fixture.nativeElement.querySelectorAll(
      '.filter-chip',
    )[1] as HTMLButtonElement;
    onlineFilter.click();
    fixture.detectChanges();

    const cards = fixture.nativeElement.querySelectorAll('.person-card');
    expect(cards.length).toBe(1);
    expect(cards[0].textContent).toContain('Maya');
  });

  it('records a like and updates the likes count', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    fixture.detectChanges();

    const likeButton = fixture.nativeElement.querySelector(
      '.connect-button',
    ) as HTMLButtonElement;
    likeButton.click();
    fixture.detectChanges();

    expect(likeButton.textContent).toContain('Liked');
    expect(fixture.nativeElement.querySelector('.nav-count').textContent).toBe('1');
  });
});
