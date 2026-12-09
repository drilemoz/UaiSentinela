import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
A=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Design586(unittest.TestCase):
    def test_shared_tokens(self):
        k=(L/'LauncherDesign.kt').read_text(); f=(R/'lib/core/uaisentinela_design.dart').read_text()
        for key,value in [('SCREEN_MARGIN_DP',16),('CARD_GAP_DP',10),('CARD_RADIUS_DP',18),('POPUP_RADIUS_DP',24),('HEADER_ICON_DP',24),('TOUCH_DP',48)]:
            self.assertIn(f'const val {key} = {value}',k)
        self.assertIn('UaiSentinelaSpacing.sm / 2',f)
        self.assertIn('UaiSentinelaRadii.large',f)
        header=(R/'lib/widgets/uaisentinela_ui.dart').read_text()
        self.assertIn('class UaiSentinelaModuleHeader',header)
        self.assertIn('automaticallyImplyLeading: false',header)
        self.assertIn('Navigator.canPop(context)',header)
    def test_folder_uses_theme_and_height(self):
        p=(L/'LauncherAppNamesDialog.kt').read_text(); e=(L/'LauncherExpandedFolder.kt').read_text()
        self.assertIn('if (expandedFolder) root.setBackgroundColor(design.surface)',p)
        self.assertIn('folderRowDp',p); self.assertIn('visibleRows * ui.dp(folderRowDp)',p)
        self.assertIn('count.visibility = if (folderSurface && items.isNotEmpty()) View.GONE',p)
        self.assertIn('LauncherDesign.POPUP_RADIUS_DP',e)
        self.assertIn('LauncherOpacityPolicy.folderColor(design.surface, opacity)',e)
        self.assertIn('if (design.dark) 0 else',e)
    def test_labels_and_distinct_icon(self):
        d=(L/'LauncherDrawerFolders.kt').read_text(); p=(L/'LauncherAppNamesDialog.kt').read_text()
        self.assertIn('folder.id == LauncherDrawerFolderPolicy.SENTINELA_ID) compactLabel(app)',d)
        self.assertIn('accessibleLabel = app.label',d)
        self.assertIn('cell.contentDescription = app.accessibleLabel',p)
        self.assertIn('R.drawable.ic_module_launcher_settings',(L/'LauncherIcons.kt').read_text())
        base=R/'tool/android/launcher/drawable'; active=R/'android/app/src/main/res/drawable'
        self.assertEqual((base/'ic_module_launcher_settings.xml').read_bytes(),(active/'ic_module_launcher_settings.xml').read_bytes())
        self.assertNotEqual((base/'ic_module_launcher_settings.xml').read_bytes(),(base/'ic_module_settings.xml').read_bytes())
    def test_drawer_and_context(self):
        a=(L/'LauncherActivity.kt').read_text(); c=(L/'LauncherContextMenu.kt').read_text()
        self.assertIn('val stackedDrawer = drawer &&',a)
        self.assertIn('drawerTools.visibility = if (drawer) View.VISIBLE else View.GONE',a)
        self.assertIn('if (stackedDrawer) LinearLayout.VERTICAL',a)
        self.assertIn('LauncherDesign.POPUP_RADIUS_DP',c)
        self.assertIn('close(); action.run()',c)
        self.assertIn('popup.isTouchable = !preview',c)
    def test_native_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(A/p.name).read_bytes(),p.name)
