/**
 * renderer.js - Fighter & Arena Canvas Rendering Engine
 * Handles fighter animations, triumphant victory poses, aura visual effects, and stage graphics.
 */

/**
 * Draws a fighter entity onto the canvas with complete state-driven animations,
 * including idle, moving, punching, kicking, special, blocking, hit, knockdown, and triumphant victory.
 *
 * @param {CanvasRenderingContext2D} ctx
 * @param {Object} p Fighter instance
 * @param {boolean} isP1 Whether this is Player 1
 * @param {number} timestamp Current frame timestamp
 */
export function drawFighter(ctx, p, isP1, timestamp = performance.now()) {
  if (!ctx || !p) return;
  ctx.save();
  ctx.translate(p.x, p.y);

  const color = p.fighter?.color || (isP1 ? '#3B82F6' : '#EF4444');

  // Torso / Body
  ctx.fillStyle = color;
  ctx.fillRect(-10, -50, 20, 35);

  // Head
  ctx.fillStyle = '#FDE047';
  ctx.beginPath();
  ctx.arc(0, -60, 10, 0, Math.PI * 2);
  ctx.fill();

  // Eyes / Mask
  ctx.fillStyle = '#0F172A';
  ctx.fillRect(p.facing > 0 ? 2 : -6, -62, 4, 3);

  // Limbs / Stance / Action poses
  ctx.strokeStyle = '#FFFFFF';
  ctx.lineWidth = 3;

  if (p.state === 'victory') {
    // Triumphant Victory Frame Sequence: Raised arms, champion bounce, and golden victory aura
    drawVictoryCelebrationEffect(ctx, p, isP1, timestamp);

    const time = timestamp * 0.008;
    const pumpL = Math.sin(time * 3) * 5;
    const pumpR = Math.cos(time * 3) * 5;

    // Left Arm raised high towards the sky
    ctx.beginPath();
    ctx.moveTo(0, -40);
    ctx.lineTo(-12 * p.facing, -72 + pumpL);
    ctx.stroke();
    ctx.fillStyle = '#FFD700';
    ctx.beginPath();
    ctx.arc(-12 * p.facing, -72 + pumpL, 4.5, 0, Math.PI * 2);
    ctx.fill();

    // Right Arm raised high with triumphant fist
    ctx.beginPath();
    ctx.moveTo(0, -40);
    ctx.lineTo(14 * p.facing, -78 + pumpR);
    ctx.stroke();
    ctx.fillStyle = '#FFD700';
    ctx.beginPath();
    ctx.arc(14 * p.facing, -78 + pumpR, 5.5, 0, Math.PI * 2);
    ctx.fill();

    // Golden crown / trophy beacon above head
    ctx.fillStyle = '#FFD700';
    ctx.beginPath();
    ctx.arc(0, -82, 6 + Math.sin(time * 4) * 2, 0, Math.PI * 2);
    ctx.fill();
  } else if (p.state === 'knockdown') {
    // Fallen KO pose
    ctx.beginPath();
    ctx.moveTo(0, -10);
    ctx.lineTo(p.facing * 18, -4);
    ctx.stroke();
  } else if (p.state === 'punching') {
    ctx.beginPath();
    ctx.moveTo(0, -40);
    ctx.lineTo(p.facing * 24, -40);
    ctx.stroke();
  } else if (p.state === 'kicking') {
    ctx.beginPath();
    ctx.moveTo(0, -20);
    ctx.lineTo(p.facing * 28, -25);
    ctx.stroke();
  } else if (p.state === 'blocking') {
    ctx.fillStyle = 'rgba(59, 130, 246, 0.4)';
    ctx.beginPath();
    ctx.arc(p.facing * 8, -40, 16, 0, Math.PI * 2);
    ctx.fill();
  } else {
    // Normal / Moving stance
    ctx.beginPath();
    ctx.moveTo(0, -15);
    ctx.lineTo(-6, 0);
    ctx.moveTo(0, -15);
    ctx.lineTo(6, 0);
    ctx.stroke();
  }

  ctx.restore();
}

/**
 * Renders the victory celebration visual effect:
 * pulsating champion aura, rotating radiant light rays, and rising sparkles.
 */
export function drawVictoryCelebrationEffect(ctx, p, isP1, timestamp = performance.now()) {
  const time = timestamp * 0.003;

  // 1. Golden Champion Radiant Halo
  const auraRadius = 46 + Math.sin(time * 4) * 8;
  ctx.fillStyle = 'rgba(255, 215, 0, 0.22)';
  ctx.beginPath();
  ctx.arc(0, -35, auraRadius, 0, Math.PI * 2);
  ctx.fill();

  // 2. Rotating radiant victory light rays (6 beams)
  ctx.save();
  ctx.translate(0, -35);
  ctx.rotate(time * 0.8);
  ctx.strokeStyle = 'rgba(255, 224, 130, 0.35)';
  ctx.lineWidth = 3;
  for (let i = 0; i < 6; i++) {
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.lineTo(Math.cos(i * Math.PI / 3) * (auraRadius + 14), Math.sin(i * Math.PI / 3) * (auraRadius + 14));
    ctx.stroke();
  }
  ctx.restore();

  // 3. Floating rising sparkles
  for (let i = 0; i < 4; i++) {
    const sparkTime = (time * 2 + i * 1.5) % 3;
    const progress = sparkTime / 3;
    const sparkY = -15 - progress * 75;
    const sparkX = Math.sin(time * 3 + i * 2) * 25;
    const alpha = Math.max(0, 1 - progress);

    ctx.fillStyle = i % 2 === 0 ? `rgba(255, 215, 0, ${alpha})` : `rgba(255, 255, 255, ${alpha})`;
    ctx.beginPath();
    ctx.arc(sparkX, sparkY, Math.max(1, 3 - progress * 2), 0, Math.PI * 2);
    ctx.fill();
  }
}

/**
 * Draws stage landmarks and backdrop art.
 */
export function drawStageLandmarks(ctx, stage, timestamp = performance.now()) {
  if (!ctx || !stage) return;
  const time = timestamp * 0.001;
  ctx.save();

  if (stage.id === 'persepolis') {
    // Ancient Persian Stone Columns
    ctx.fillStyle = 'rgba(255, 215, 0, 0.12)';
    [40, 110, 240, 310].forEach(cx => {
      ctx.fillRect(cx - 10, 50, 20, 170);
      ctx.fillRect(cx - 16, 45, 32, 10);
      ctx.fillRect(cx - 14, 210, 28, 10);
    });
  } else if (stage.id === 'fjord') {
    // Shimmering Aurora Borealis & Snowy Peaks
    ctx.fillStyle = 'rgba(104, 210, 232, 0.22)';
    ctx.beginPath();
    ctx.moveTo(0, 70);
    ctx.bezierCurveTo(90, 40 + Math.sin(time) * 15, 200, 90 + Math.cos(time) * 15, 350, 50);
    ctx.lineTo(350, 150);
    ctx.lineTo(0, 150);
    ctx.fill();
    // Peaks
    ctx.fillStyle = '#162A45';
    ctx.beginPath();
    ctx.moveTo(30, 220); ctx.lineTo(90, 120); ctx.lineTo(150, 220);
    ctx.moveTo(180, 220); ctx.lineTo(260, 100); ctx.lineTo(330, 220);
    ctx.fill();
  } else if (stage.id === 'crags') {
    // Standing Monolith Stones & Celtic Mist
    ctx.fillStyle = '#213023';
    [60, 140, 220, 290].forEach(sx => {
      ctx.beginPath();
      ctx.moveTo(sx - 12, 220);
      ctx.lineTo(sx - 8, 110);
      ctx.lineTo(sx + 8, 115);
      ctx.lineTo(sx + 12, 220);
      ctx.fill();
    });
  } else if (stage.id === 'imperial_gate') {
    // Joseon Pagoda Roof & Lanterns
    ctx.fillStyle = '#21182B';
    ctx.beginPath();
    ctx.moveTo(40, 130);
    ctx.quadraticCurveTo(175, 90, 310, 130);
    ctx.lineTo(290, 145);
    ctx.quadraticCurveTo(175, 115, 60, 145);
    ctx.fill();
    // Glowing Lanterns
    ctx.fillStyle = '#EF4444';
    ctx.beginPath();
    ctx.arc(90, 155, 6, 0, Math.PI * 2);
    ctx.arc(260, 155, 6, 0, Math.PI * 2);
    ctx.fill();
  } else if (stage.id === 'savanna') {
    // Glowing Sun & Acacia Silhouette
    ctx.fillStyle = 'rgba(255, 200, 50, 0.4)';
    ctx.beginPath();
    ctx.arc(175, 110, 42, 0, Math.PI * 2);
    ctx.fill();
    // Acacia tree
    ctx.fillStyle = '#1F0D05';
    ctx.fillRect(270, 130, 8, 90);
    ctx.beginPath();
    ctx.ellipse(274, 130, 45, 12, 0, 0, Math.PI * 2);
    ctx.fill();
  } else if (stage.id === 'celestial_spire') {
    // Astral Arcane Rune Circle
    ctx.save();
    ctx.translate(175, 100);
    ctx.rotate(time * 0.4);
    ctx.strokeStyle = 'rgba(181, 23, 158, 0.35)';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(0, 0, 50, 0, Math.PI * 2);
    ctx.arc(0, 0, 35, 0, Math.PI * 2);
    for (let i = 0; i < 8; i++) {
      ctx.moveTo(0, 0);
      ctx.lineTo(Math.cos(i * Math.PI / 4) * 50, Math.sin(i * Math.PI / 4) * 50);
    }
    ctx.stroke();
    ctx.restore();
  } else if (stage.id === 'temple_ra') {
    // Desert Pyramids
    ctx.fillStyle = '#3A270D';
    ctx.beginPath();
    ctx.moveTo(40, 220); ctx.lineTo(120, 110); ctx.lineTo(200, 220);
    ctx.moveTo(170, 220); ctx.lineTo(250, 90); ctx.lineTo(330, 220);
    ctx.fill();
  } else if (stage.id === 'metropolis_1942') {
    // Noir Skyscrapers & Searchlights
    ctx.fillStyle = '#11101E';
    [20, 80, 150, 220, 280].forEach((bx, idx) => {
      const bh = 70 + (idx % 3) * 35;
      ctx.fillRect(bx, 220 - bh, 45, bh);
    });
    // Searchlight beam
    ctx.save();
    ctx.translate(70, 220);
    ctx.rotate(Math.sin(time) * 0.4 - 0.4);
    ctx.fillStyle = 'rgba(255, 0, 85, 0.12)';
    ctx.beginPath();
    ctx.moveTo(-5, 0); ctx.lineTo(-30, -220); ctx.lineTo(30, -220); ctx.lineTo(5, 0);
    ctx.fill();
    ctx.restore();
  } else if (stage.id === 'brazil_octagon') {
    // Octagon Championship Arena Cage
    ctx.strokeStyle = 'rgba(16, 185, 129, 0.2)';
    ctx.lineWidth = 1;
    for (let x = 0; x <= 350; x += 15) {
      ctx.beginPath(); ctx.moveTo(x, 120); ctx.lineTo(x, 220); ctx.stroke();
    }
    for (let y = 120; y <= 220; y += 15) {
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(350, y); ctx.stroke();
    }
  } else if (stage.id === 'abyss') {
    // Molten Magma Pillars & Lava Glow
    ctx.fillStyle = 'rgba(255, 69, 0, 0.25)';
    ctx.beginPath();
    ctx.arc(80, 220, 30 + Math.sin(time * 3) * 6, Math.PI, 0);
    ctx.arc(260, 220, 36 + Math.cos(time * 3) * 6, Math.PI, 0);
    ctx.fill();
  }

  ctx.restore();
}
