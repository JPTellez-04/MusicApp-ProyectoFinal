<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\JsonResponse;

class CommunityController extends Controller
{
    public function index(): JsonResponse
    {
        $users = User::query()
            ->select('id', 'name')
            ->withCount('favorites')
            ->orderBy('name')
            ->paginate(15);

        return response()->json([
            'data' => $users->getCollection()
                ->map(fn (User $user) => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'favorites_count' => $user->favorites_count,
                ])
                ->values(),
            'meta' => [
                'current_page' => $users->currentPage(),
                'last_page' => $users->lastPage(),
                'total' => $users->total(),
            ],
        ]);
    }

    public function show(int $userId): JsonResponse
    {
        $user = User::query()
            ->select('id', 'name')
            ->withCount('favorites')
            ->findOrFail($userId);

        $favorites = $user->favorites()
            ->latest()
            ->paginate(20, [
                'musicbrainz_id',
                'title',
                'artist',
                'album',
                'cover_url',
            ]);

        return response()->json([
            'data' => [
                'user' => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'favorites_count' => $user->favorites_count,
                ],
                'favorites' => $favorites->getCollection()
                    ->map(fn ($favorite) => [
                        'musicbrainz_id' => $favorite->musicbrainz_id,
                        'title' => $favorite->title,
                        'artist' => $favorite->artist,
                        'album' => $favorite->album,
                        'cover_url' => $favorite->cover_url,
                    ])
                    ->values(),
                'meta' => [
                    'current_page' => $favorites->currentPage(),
                    'last_page' => $favorites->lastPage(),
                    'total' => $favorites->total(),
                ],
            ],
        ]);
    }
}