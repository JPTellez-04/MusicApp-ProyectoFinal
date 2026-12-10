<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Services\MusicBrainzService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Client\ConnectionException;
use Illuminate\Http\Client\RequestException;

class SongController extends Controller
{
    public function search(
        Request $request,
        MusicBrainzService $musicBrainz
    ): JsonResponse {
        $validated = $request->validate([
            'q' => ['required', 'string', 'min:2', 'max:100'],
        ]);

        
        try {
            $songs = $musicBrainz->searchRecordings($validated['q']);
        
            return response()->json([
                'data' => $songs,
            ]);
        } catch (RequestException $e) {
            $upstreamStatus = $e->response->status();
        
            $message = match ($upstreamStatus) {
                429 => 'El servicio de canciones está ocupado. Intenta de nuevo en un momento.',
                503 => 'El servicio de canciones no está disponible temporalmente. Intenta de nuevo.',
                default => 'No se pudo completar la búsqueda de canciones. Intenta de nuevo.',
            };
        
            return response()->json([
                'message' => $message,
            ], 503);
        } catch (ConnectionException $e) {
            return response()->json([
                'message' => 'No se pudo conectar con el servicio de canciones. Intenta de nuevo.',
            ], 503);
        }
    }
}