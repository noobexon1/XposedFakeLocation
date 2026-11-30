---
title: Routes
description: Play back a path at configurable speed — straight lines or along real roads.
---

Play back a path at a configurable speed — straight lines or along real roads.

## Creating a route

1. Tap the **mode selector** on the map and switch to **Route** mode.
2. Tap the map to add waypoints. A line connects each pair.
3. Tap a line segment to set its **speed** and whether it follows roads.

## Road following

Enable **Follow roads** on a segment to have it trace the nearest streets (car, bike, or foot, based on speed). The road path is loaded from the routing server and saved with the route — offline playback works once loaded.

A red ⚠ badge on a segment means its road path failed to load. Tap it to retry, or choose to play it as a straight line.

## Playback controls

Press **Play** (▶) to start. A floating overlay and notification give you pause, skip and stop controls.

Options during or before playback:
- **Loop** — restart the route when it ends
- **Reverse** — play backwards on the next loop

## Saving routes

Tap the **star** icon to save the current route to Favorites. Routes are stored with their road paths, so they play correctly offline.

## Settings

Go to **Settings → Routes** to configure:
- Default speed
- Wait time between points
- Speed variation (adds natural variation around the set speed)

## Routing server

The default routing server is `routing.openstreetmap.de` (OSRM). Change it in **Settings → Search & routing** to use your own OSRM instance.
