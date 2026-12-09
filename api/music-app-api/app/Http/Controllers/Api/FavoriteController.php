<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class FavoriteController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $favorites = $request->user()
            ->favorites()
            ->latest()
            ->get();

        return response()->json([
            'data' => $favorites,
        ]);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'musicbrainz_id' => ['required', 'uuid'],
            'title' => ['required', 'string', 'max:255'],
            'artist' => ['required', 'string', 'max:255'],
            'album' => ['nullable', 'string', 'max:255'],
            'cover_url' => ['nullable', 'url', 'max:2048'],
        ]);

        $favorite = $request->user()
            ->favorites()
            ->firstOrCreate(
                ['musicbrainz_id' => $data['musicbrainz_id']],
                $data
            );

        return response()->json([
            'data' => $favorite,
        ], 201);
    }

    public function destroy(
        Request $request,
        string $musicbrainzId
    ): JsonResponse {
        $favorite = $request->user()
            ->favorites()
            ->where('musicbrainz_id', $musicbrainzId)
            ->first();

        if (! $favorite) {
            return response()->json([
                'message' => 'Canción favorita no encontrada.',
            ], 404);
        }

        $favorite->delete();

        return response()->json([
            'message' => 'Canción eliminada de favoritos.',
        ]);
    }
}