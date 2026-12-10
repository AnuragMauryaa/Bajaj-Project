import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface Profile {
  id: string;
  name: string;
  age: number;
  city: string;
  occupation: string;
  bio: string;
  imageUrl: string;
  interests: string[];
  distance: number;
  online: boolean;
  verified: boolean;
  compatibility: number;
}

interface LikeResponse {
  liked: boolean;
}

export interface MatchSummary {
  likedCount: number;
  profileIds: string[];
}

@Injectable({ providedIn: 'root' })
export class ProfileApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8081/api/profiles';

  getProfiles(): Observable<Profile[]> {
    return this.http.get<Profile[]>(this.baseUrl);
  }
}

@Injectable({ providedIn: 'root' })
export class DiscoveryApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8082/api';

  like(profileId: string): Observable<LikeResponse> {
    return this.http.post<LikeResponse>(
      `${this.baseUrl}/likes/${encodeURIComponent(profileId)}`,
      {},
    );
  }

  getMatches(): Observable<MatchSummary> {
    return this.http.get<MatchSummary>(`${this.baseUrl}/matches`);
  }
}
