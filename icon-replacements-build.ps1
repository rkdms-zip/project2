$ErrorActionPreference = 'Stop'
$base = Join-Path $PSScriptRoot 'android/app/src/main'
$out = Join-Path $PSScriptRoot 'icon-replacements/main'
$utf8 = [System.Text.UTF8Encoding]::new($false)
$changed = @()
foreach ($file in Get-ChildItem -LiteralPath $base -Recurse -File | Where-Object { $_.Extension -in '.xml', '.java' }) {
    $relative = $file.FullName.Substring($base.Length + 1).Replace('\', '/')
    $original = [IO.File]::ReadAllText($file.FullName)
    $s = $original
    if ($relative.StartsWith('res/layout/')) {
        $s = $s.Replace('@drawable/ic_back', '@drawable/back_w').Replace('@drawable/ic_favorite_border', '@drawable/heart_w').Replace('@drawable/notification_g', '@drawable/notification_w')
    }
    if ($relative -eq 'res/layout/top_header.xml') {
        $replacement = @'
    <ImageView
        android:id="@+id/btnMenu"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:layout_marginStart="2dp"
        android:background="?attr/selectableItemBackgroundBorderless"
        android:clickable="true"
        android:focusable="true"
        android:contentDescription="메뉴 열기"
        android:padding="8dp"
        android:scaleType="fitCenter"
        android:src="@drawable/menu_w" />
'@
        $s = [regex]::Replace($s, '<TextView\s+android:id="@\+id/btnMenu"[\s\S]*?/>', $replacement.TrimStart())
    }
    if ($relative -eq 'res/layout/hamburger.xml') {
        $s = $s.Replace('@drawable/mypage_g', '@drawable/my_w')
        $s = $s.Replace('android:drawableStart="@drawable/home_g"', '')
    }
    if ($relative -eq 'res/layout/activity_board.xml') {
        $s = $s.Replace('@android:drawable/ic_input_add', '@drawable/add_w').Replace('app:tint="#FFFFFF"', 'app:tint="@null"')
    }
    if ($relative -eq 'res/layout/activity_chatbot.xml') {
        $replacement = @'
<ImageButton
                android:id="@+id/btnSend"
                android:layout_width="45dp"
                android:layout_height="45dp"
                android:layout_marginStart="10dp"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="메시지 전송"
                android:padding="10dp"
                android:scaleType="fitCenter"
                android:src="@drawable/send_w" />
'@
        $s = [regex]::Replace($s, '<Button\s+android:id="@\+id/btnSend"[\s\S]*?/>', $replacement)
    }
    if ($relative.EndsWith('/ChatbotActivity.java')) {
        $s = $s.Replace('import android.widget.Button;', 'import android.widget.ImageButton;').Replace('private Button btnSend;', 'private ImageButton btnSend;')
    }
    if ($relative.EndsWith('/Hamburger.java')) {
        $s = $s.Replace('import android.app.Activity;', "import android.app.Activity;`nimport android.graphics.drawable.Drawable;`nimport androidx.appcompat.content.res.AppCompatResources;")
        $s = $s.Replace('private final TextView btnMenu;', 'private final View btnMenu;')
        $s = $s.Replace('        setup();', "        setup();`n        setupMenuIcons();")
        $helper = @'
    private void setMenuIcon(int viewId, int drawableId) {
        TextView menu = activity.findViewById(viewId);
        if (menu == null) return;
        Drawable icon = AppCompatResources.getDrawable(activity, drawableId);
        if (icon == null) return;
        float density = activity.getResources().getDisplayMetrics().density;
        int size = Math.round(24 * density);
        icon = icon.mutate();
        icon.setBounds(0, 0, size, size);
        menu.setCompoundDrawablesRelative(icon, null, null, null);
        menu.setCompoundDrawablePadding(Math.round(12 * density));
    }

    private void setupMenuIcons() {
        setMenuIcon(R.id.drawerHome, R.drawable.home_w);
        setMenuIcon(R.id.drawerPolicy, R.drawable.filter_w);
        setMenuIcon(R.id.drawerRecommendation, R.drawable.recommend_w);
        setMenuIcon(R.id.drawerBookmark, R.drawable.heart_w);
        setMenuIcon(R.id.drawerCalendar, R.drawable.calendar_w);
        setMenuIcon(R.id.drawerResume, R.drawable.document_w);
        setMenuIcon(R.id.drawerInterview, R.drawable.interview_w);
        setMenuIcon(R.id.drawerCommunity, R.drawable.community_w);
        setMenuIcon(R.id.drawerMyPosts, R.drawable.document_w);
        setMenuIcon(R.id.drawerMyComments, R.drawable.comment_w);
        setMenuIcon(R.id.drawerLikedPosts, R.drawable.heart_w);
        setMenuIcon(R.id.drawerMyPage, R.drawable.my_w);
        setMenuIcon(R.id.drawerSettings, R.drawable.settings_w);
        setMenuIcon(R.id.btnLogout, R.drawable.logout_w);
    }

'@
        $s = $s.Replace('    private void setup() {', $helper + "`n    private void setup() {")
    }
    if ($relative.StartsWith('java/')) {
        $s = $s.Replace('R.drawable.ic_favorite_border', 'R.drawable.heart_w').Replace('R.drawable.ic_favorite', 'R.drawable.heart_b')
    }
    if ($relative.EndsWith('/PostAdapter.java') -or $relative.EndsWith('/PostDetailActivity.java')) {
        $s = $s.Replace('android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FF0000"))', 'null').Replace('android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#757575"))', 'null')
        $s = $s.Replace('// 빨간색 틴트 적용', '// PNG 원본의 검정색 사용').Replace('// 회색(또는 기존 기본 색상) 틴트 적용', '// PNG 원본의 검정색 사용')
    }
    if ($s -ne $original) {
        $target = Join-Path $out $relative
        [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($target)) | Out-Null
        [IO.File]::WriteAllText($target, $s, $utf8)
        if ($file.Extension -eq '.xml') { $null = [xml]$s }
        $changed += $relative
    }
}
$lines = @('# 아이콘 교체 완성본 — 4~7단계', '', '각 완성본은 부분 코드가 아니라 파일 전체입니다. 원본 앱 파일은 수정하지 않았습니다.', '', '## 가장 간단한 적용 방법', '', '1. 이 폴더의 main 폴더를 엽니다.', '2. 안에 있는 java와 res 폴더를 함께 복사합니다.', '3. 프로젝트의 android/app/src/main 폴더 안에 붙여넣습니다.', '4. 같은 이름의 파일은 교체합니다. 기존 폴더를 삭제하지 마세요.', '', '2~3단계의 bottom_menu.xml과 BottomMenu.java는 이 묶음에 없으므로 이미 적용한 내용이 유지됩니다.', '', '## 파일별 전체 코드 복사', '', '완성본 링크를 열어 Ctrl+A, Ctrl+C한 후 원본 파일에서 Ctrl+A, Ctrl+V, Ctrl+S 합니다.', '', '| 완성본 | 덮어쓸 원본 |', '|---|---|')
foreach ($relative in $changed) {
    $sourceLink = (Join-Path $out $relative).Replace('\', '/')
    $targetLink = (Join-Path $base $relative).Replace('\', '/')
    $lines += "| [$relative](<$sourceLink>) | [원본](<$targetLink>) |"
}
$lines += @('', '## 확인 사항', '', '- XML 문법과 이미지 참조를 점검했습니다. Android 빌드 및 기기 실행은 하지 않았습니다.', '- 전송 버튼은 흰 입력 영역 위 검정 아이콘으로 표시됩니다.', '- 뒤로가기는 제공한 back_w 이미지를 사용합니다.', '- 도움말은 현재 메뉴가 없어 새로 추가하지 않았습니다.', '- 변경 후 앱을 실행해 메뉴 열기, 전송, 하트 선택/해제를 확인하세요.')
[IO.File]::WriteAllLines((Join-Path $PSScriptRoot 'icon-replacements/붙여넣기-안내.md'), $lines, $utf8)
Write-Output "Prepared $($changed.Count) complete replacement files; XML parsing passed."
$changed
