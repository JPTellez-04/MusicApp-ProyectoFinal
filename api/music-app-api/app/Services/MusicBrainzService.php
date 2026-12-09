<?php

namespace App\Services;

use Illuminate\Support\Facades\Http;

class MusicBrainzService
{
    public function searchRecordings(string $query): array
    {
        $response = Http::withHeaders([
            'User-Agent' => 'MusicApp/1.0 (student project)',
            'Accept' => 'application/json',
        ])
            ->timeout(10)
            ->get('https://musicbrainz.org/ws/2/recording', [
                'query' => $query,
                'fmt' => 'json',
                'limit' => 20,
            ]);

        $response->throw();

        return collect($response->json('recordings', []))
            ->map(function (array $recording): array {
                $artist = collect($recording['artist-credit'] ?? [])
                    ->pluck('name')
                    ->filter()
                    ->implode(', ');

                $release = $recording['releases'][0] ?? [];

                return [
                    'musicbrainz_id' => $recording['id'] ?? null,
                    'title' => $recording['title'] ?? 'Sin título',
                    'artist' => $artist ?: 'Artista desconocido',
                    'album' => $release['title'] ?? null,
                    'release_date' => $release['date'] ?? null,
                    'cover_url' => isset($release['id'])
                        ? 'https://coverartarchive.org/release/' . $release['id'] . '/front'
                        : null,
                ];
            })
            ->filter(fn (array $song) => $song['musicbrainz_id'] !== null)
            ->values()
            ->all();
    }
}