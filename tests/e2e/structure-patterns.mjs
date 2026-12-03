const { scenario, command, camera, screenshot, waitFor } = await import(process.env.HARNESS_E2E_LIB);

async function settle(ms) {
  const start = Date.now();
  await waitFor(() => Date.now(), (now) => now - start >= ms, ms + 2000);
}

await scenario(async ({ clients }) => {
  const client = clients[0];

  // Spectator mode lets the camera hover over the gallery without the server's flight check.
  command(client, 'gamemode spectator');
  command(client, 'time set noon');
  command(client, 'forceload add -32 -32 32 32');
  command(client, 'fill -30 63 -30 30 63 30 minecraft:smooth_stone');
  command(client, 'place template tfcspells:pattern_gallery -27 64 -27');

  const labels = [
    'Mountain A', 'Mountain B', 'Mangrove A', 'Mangrove B',
    'Pyromancer A', 'Pyromancer B', 'Evoker A', 'Evoker B',
    'Ice Den A', 'Ice Den B', 'Icebreaker A', 'Icebreaker B',
    'Catacombs A', 'Catacombs B', 'Battleground', 'Citadel',
  ];
  labels.forEach((label, index) => {
    const x = -21 + (index % 4) * 14;
    const z = -21 + Math.floor(index / 4) * 14;
    command(client, `summon minecraft:text_display ${x} 75 ${z} {text:'{"text":"${label}","color":"white"}',billboard:"center",background:1073741824,shadow:1b,transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[3f,3f,3f]}}`);
  });

  // Load and render the gallery around the player before moving to the comparison views.
  await camera(client, { x: 0.5, y: 80.0, z: 0.5, yaw: 0, pitch: 20 });
  await settle(5000);

  await camera(client, { x: 0.5, y: 91.0, z: -66.0, yaw: 0, pitch: 34 });
  await settle(2000);
  screenshot(client, 'AC-F001-011', 'actual-pieces-north');

  await camera(client, { x: 0.5, y: 91.0, z: 66.0, yaw: 180, pitch: 34 });
  await settle(2000);
  screenshot(client, 'AC-F001-011', 'actual-pieces-south');
});
