<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Services\MusicBrainzService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class SongController extends Controller
{
    public function search(
        Request $request,
        MusicBrainzService $musicBrainz
    ): JsonResponse {
        $validated = $request->validate([
            'q' => ['required', 'string', 'min:2', 'max:100'],
        ]);

        $songs = $musicBrainz->searchRecordings($validated['q']);

        return response()->json([
            'data' => $songs,
        ]);
    }
}