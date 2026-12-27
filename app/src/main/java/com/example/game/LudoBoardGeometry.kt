package com.example.game

object LudoBoardGeometry {
  const val GRID_SIZE = 15
  const val TRACK_LENGTH = 52
  const val HOME_PROGRESS = 56

  // 52 outer track squares clockwise starting from Red's start square (6, 1)
  val mainTrack: List<BoardCoord> = listOf(
    // Red side -> up toward Green (0..12)
    BoardCoord(6f, 1f),  // 0  - RED start (safe)
    BoardCoord(6f, 2f),  // 1
    BoardCoord(6f, 3f),  // 2
    BoardCoord(6f, 4f),  // 3
    BoardCoord(6f, 5f),  // 4
    BoardCoord(5f, 6f),  // 5
    BoardCoord(4f, 6f),  // 6
    BoardCoord(3f, 6f),  // 7
    BoardCoord(2f, 6f),  // 8  - STAR (safe)
    BoardCoord(1f, 6f),  // 9
    BoardCoord(0f, 6f),  // 10
    BoardCoord(0f, 7f),  // 11 - Green home turn-in
    BoardCoord(0f, 8f),  // 12

    // Green side -> right toward Yellow (13..25)
    BoardCoord(1f, 8f),  // 13 - GREEN start (safe)
    BoardCoord(2f, 8f),  // 14
    BoardCoord(3f, 8f),  // 15
    BoardCoord(4f, 8f),  // 16
    BoardCoord(5f, 8f),  // 17
    BoardCoord(6f, 9f),  // 18
    BoardCoord(6f, 10f), // 19
    BoardCoord(6f, 11f), // 20
    BoardCoord(6f, 12f), // 21 - STAR (safe)
    BoardCoord(6f, 13f), // 22
    BoardCoord(6f, 14f), // 23
    BoardCoord(7f, 14f), // 24 - Yellow home turn-in
    BoardCoord(8f, 14f), // 25

    // Yellow side -> down toward Blue (26..38)
    BoardCoord(8f, 13f), // 26 - YELLOW start (safe)
    BoardCoord(8f, 12f), // 27
    BoardCoord(8f, 11f), // 28
    BoardCoord(8f, 10f), // 29
    BoardCoord(8f, 9f),  // 30
    BoardCoord(9f, 8f),  // 31
    BoardCoord(10f, 8f), // 32
    BoardCoord(11f, 8f), // 33
    BoardCoord(12f, 8f), // 34 - STAR (safe)
    BoardCoord(13f, 8f), // 35
    BoardCoord(14f, 8f), // 36
    BoardCoord(14f, 7f), // 37 - Blue home turn-in
    BoardCoord(14f, 6f), // 38

    // Blue side -> left toward Red (39..51)
    BoardCoord(13f, 6f), // 39 - BLUE start (safe)
    BoardCoord(12f, 6f), // 40
    BoardCoord(11f, 6f), // 41
    BoardCoord(10f, 6f), // 42
    BoardCoord(9f, 6f),  // 43
    BoardCoord(8f, 5f),  // 44
    BoardCoord(8f, 4f),  // 45
    BoardCoord(8f, 3f),  // 46
    BoardCoord(8f, 2f),  // 47 - STAR (safe)
    BoardCoord(8f, 1f),  // 48
    BoardCoord(8f, 0f),  // 49
    BoardCoord(7f, 0f),  // 50 - Red home turn-in
    BoardCoord(6f, 0f),  // 51
  )

  val safeTrackIndices: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)
  val starTrackIndices: Set<Int> = setOf(8, 21, 34, 47)

  val startTrackIndexByColor: Map<LudoColor, Int> = mapOf(
    LudoColor.RED to 0,
    LudoColor.GREEN to 13,
    LudoColor.YELLOW to 26,
    LudoColor.BLUE to 39,
  )

  val homeColumns: Map<LudoColor, List<BoardCoord>> = mapOf(
    LudoColor.RED to listOf(
      BoardCoord(7f, 1f), BoardCoord(7f, 2f), BoardCoord(7f, 3f), BoardCoord(7f, 4f), BoardCoord(7f, 5f)
    ),
    LudoColor.GREEN to listOf(
      BoardCoord(1f, 7f), BoardCoord(2f, 7f), BoardCoord(3f, 7f), BoardCoord(4f, 7f), BoardCoord(5f, 7f)
    ),
    LudoColor.YELLOW to listOf(
      BoardCoord(7f, 13f), BoardCoord(7f, 12f), BoardCoord(7f, 11f), BoardCoord(7f, 10f), BoardCoord(7f, 9f)
    ),
    LudoColor.BLUE to listOf(
      BoardCoord(13f, 7f), BoardCoord(12f, 7f), BoardCoord(11f, 7f), BoardCoord(10f, 7f), BoardCoord(9f, 7f)
    ),
  )

  // Center home slot offsets inside each color's triangle (row, col cell centers)
  val homeGoalSlots: Map<LudoColor, List<BoardCoord>> = mapOf(
    LudoColor.RED to listOf(
      BoardCoord(6.55f, 6.25f),
      BoardCoord(7.45f, 6.25f),
      BoardCoord(6.80f, 6.62f),
      BoardCoord(7.20f, 6.62f),
    ),
    LudoColor.GREEN to listOf(
      BoardCoord(6.25f, 6.55f),
      BoardCoord(6.25f, 7.45f),
      BoardCoord(6.62f, 6.80f),
      BoardCoord(6.62f, 7.20f),
    ),
    LudoColor.YELLOW to listOf(
      BoardCoord(6.55f, 7.75f),
      BoardCoord(7.45f, 7.75f),
      BoardCoord(6.80f, 7.38f),
      BoardCoord(7.20f, 7.38f),
    ),
    LudoColor.BLUE to listOf(
      BoardCoord(7.75f, 6.55f),
      BoardCoord(7.75f, 7.45f),
      BoardCoord(7.38f, 6.80f),
      BoardCoord(7.38f, 7.20f),
    ),
  )

  // 4 circular pawn bases centered inside each 6x6 yard (inner pad is offset 1..4)
  val yardSlots: Map<LudoColor, List<BoardCoord>> = mapOf(
    LudoColor.RED to listOf(
      BoardCoord(1.8f, 1.8f), BoardCoord(1.8f, 3.2f),
      BoardCoord(3.2f, 1.8f), BoardCoord(3.2f, 3.2f),
    ),
    LudoColor.GREEN to listOf(
      BoardCoord(1.8f, 10.8f), BoardCoord(1.8f, 12.2f),
      BoardCoord(3.2f, 10.8f), BoardCoord(3.2f, 12.2f),
    ),
    LudoColor.YELLOW to listOf(
      BoardCoord(10.8f, 10.8f), BoardCoord(10.8f, 12.2f),
      BoardCoord(12.2f, 10.8f), BoardCoord(12.2f, 12.2f),
    ),
    LudoColor.BLUE to listOf(
      BoardCoord(10.8f, 1.8f), BoardCoord(10.8f, 3.2f),
      BoardCoord(12.2f, 1.8f), BoardCoord(12.2f, 3.2f),
    ),
  )

  fun cellCenterForToken(token: Token): BoardCoord = cellCenterForProgress(token.color, token.id, token.progress)

  fun cellCenterForProgress(color: LudoColor, tokenId: Int, progress: Int): BoardCoord {
    return when {
      progress < 0 -> yardSlots.getValue(color)[tokenId.coerceIn(0, 3)]
      progress in 0..50 -> {
        val trackIdx = (color.startTrackIndex + progress) % TRACK_LENGTH
        mainTrack[trackIdx]
      }
      progress in 51..55 -> homeColumns.getValue(color)[progress - 51]
      else -> homeGoalSlots.getValue(color)[tokenId.coerceIn(0, 3)]
    }
  }
}
