import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R / "tool/android/launcher_home"

class Press535(unittest.TestCase):
    def setUp(self):
        self.s = (L / "LauncherActivity.kt").read_text()

    def test_preview_keeps_gesture_and_never_takes_focus(self):
        timer = self.s.split("private val appPressMenu = Runnable {")[1].split("private var workspaceRefreshPending")[0]
        self.assertIn("preview = true", timer)
        self.assertNotIn("gestureConsumed = true", timer)
        self.assertNotIn("clearAppPress()\n            gestureStart", timer)
        self.assertIn("popup.isFocusable = !preview; popup.isTouchable = !preview", (L/"LauncherContextMenu.kt").read_text())
        self.assertIn("if (!preview) menu.showDialog(compactActions)", (L/"LauncherContextPopup.kt").read_text())

    def test_release_or_drag_closes_preview_first(self):
        clear = self.s.split("private fun clearAppPress()")[1].split("private fun queueAppPress")[0]
        self.assertIn("contextPopup.dismissPreview()", clear)
        self.assertIn("preview?.dismiss()", (L/"LauncherContextPopup.kt").read_text())
        route = self.s.split("pendingAppPress?.let { original ->")[1].split("// Preserve ACTION_DOWN coordinates")[0]
        self.assertLess(route.index("clearAppPress()"), route.index("beginDrawerDrag(tile, it)"))
        self.assertIn("beginDirectWorkspaceDrag(tile, it)", route)
        self.assertIn("showAppActions(press.app, press.tile)", route)

    def test_no_grid_rebinding_during_touch_or_menu(self):
        pre = self.s.split("private val drawerGeometryPreDraw")[1].split("private var drawerPageSize")[0]
        self.assertIn("gridPressPoint != null || pendingAppPress != null || localDrag != null || appActionsPopup != null", pre)
        self.assertIn("LauncherGridHit.matchesPress(grid, press.tile, press.position, press.app.component", self.s)
        self.assertIn("grid.indexOfChild(tile) >= 0", (L/"LauncherGridHit.kt").read_text())
        self.assertIn("!organizing && localDrag == null", self.s)

    def test_menu_stays_in_window(self):
        menu = (L/"LauncherContextMenu.kt").read_text()
        self.assertIn("anchor.isAttachedToWindow && anchor.isShown", menu)
        self.assertIn("popup.showAsDropDown(anchor, placement.xOffset, placement.yOffset", menu)
        self.assertIn("popup.showAtLocation(root, Gravity.CENTER, 0, 0)", menu)
        self.assertIn("if (preview) heldAppMenu = popup", (L/"LauncherContextPopup.kt").read_text())
        self.assertIn("if (heldAppMenu === popup) heldAppMenu = null", (L/"LauncherContextPopup.kt").read_text())

    def test_source_mirror(self):
        a = L / "LauncherActivity.kt"
        b = R / "android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt"
        self.assertEqual(a.read_bytes(), b.read_bytes())
