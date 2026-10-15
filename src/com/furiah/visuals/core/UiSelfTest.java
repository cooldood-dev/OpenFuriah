/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.HudCostProbe;
import com.furiah.visuals.core.NameCostProbe;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.UiChatTest;
import com.furiah.visuals.core.UiIntegrationTest;
import com.furiah.visuals.core.UiItemHudTest;
import com.furiah.visuals.core.UiMoveHudTest;
import com.furiah.visuals.core.UiNametagTest;
import com.furiah.visuals.core.UiScoreboardTest;
import com.furiah.visuals.core.UiTabTest;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.hud.HudGlint;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.ui.chat.ChatElement;
import com.furiah.visuals.module.ui.crosshair.CrosshairElement;
import com.furiah.visuals.module.ui.itemhud.ItemHudElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.ui.tab.TabElement;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.setting.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;

final class UiSelfTest {
    private static final String[][] SCRIPT = new String[][]{{"report", "1"}, {"menu", "20"}, {"page", "40"}, {"shot:ui_01_page_crosshair", "1"}, {"tab:scoreboard", "4"}, {"shot:ui_02_tab_sliding", "1"}, {"top", "30"}, {"shot:ui_03_tab_scoreboard", "1"}, {"tab:itemhud", "40"}, {"shot:ui_04_tab_itemhud", "1"}, {"apply", "20"}, {"report", "1"}, {"shot:ui_05_applied", "1"}, {"vanilla", "20"}, {"report", "1"}, {"shot:ui_06_vanilla", "1"}, {"scroll:400", "30"}, {"glint:0.5", "5"}, {"shot:ui_07_look_glint", "1"}, {"set:glintSync=WAVE", "5"}, {"glint:0.35", "5"}, {"shot:ui_08_look_wave", "1"}, {"set:glintSync=TOGETHER", "2"}, {"glint:NaN", "2"}, {"theme:LIGHT", "40"}, {"shot:ui_09_look_light", "1"}, {"theme:LIQUID_GLASS", "40"}, {"shot:ui_10_look_glass", "1"}, {"theme:DARK", "10"}, {"top", "20"}, {"search:hotbar", "30"}, {"shot:ui_11_search_hotbar", "1"}, {"search:", "10"}, {"close", "10"}, {"report", "1"}};
    private static final String[][] CROSSHAIR_SCRIPT = new String[][]{{"xreset", "2"}, {"report", "1"}, {"xgive:diamond_sword", "10"}, {"shot:ui_x01_off_vanilla", "1"}, {"set:crosshair.enabled=true", "10"}, {"xstate", "1"}, {"shot:ui_x02_classic", "1"}, {"set:crosshair.style=CIRCLE_CROSS", "6"}, {"shot:ui_x03_circle_cross", "1"}, {"set:crosshair.style=BRACKETS", "4"}, {"xforce:target=1", "6"}, {"shot:ui_x04_brackets_on_target", "1"}, {"xforce:target=-1", "2"}, {"set:crosshair.style=SPINNER", "6"}, {"shot:ui_x05_spinner", "1"}, {"set:crosshair.style=RED_DOT", "6"}, {"shot:ui_x06_red_dot", "1"}, {"set:crosshair.style=RETICLE", "6"}, {"shot:ui_x07_reticle", "1"}, {"set:crosshair.style=CHEVRON", "6"}, {"shot:ui_x08_chevron", "1"}, {"set:crosshair.style=CLASSIC", "4"}, {"set:crosshair.outerShow=true", "2"}, {"set:crosshair.innerOffset=-2", "4"}, {"shot:ui_x09_builder_solid_plus_outer", "1"}, {"set:crosshair.top=false", "4"}, {"shot:ui_x10_t_style", "1"}, {"set:crosshair.top=true", "2"}, {"set:crosshair.innerOffset=3", "2"}, {"set:crosshair.innerMoveError=true", "2"}, {"set:crosshair.split=true", "2"}, {"xforce:move=1", "6"}, {"shot:ui_x11_split_moving", "1"}, {"xforce:move=-1", "2"}, {"xforce:move=0", "4"}, {"shot:ui_x11b_split_back_to_center", "1"}, {"xforce:move=-1", "2"}, {"set:crosshair.split=false", "2"}, {"set:crosshair.innerMoveError=false", "2"}, {"set:crosshair.outerShow=false", "2"}, {"set:crosshair.glow=true", "4"}, {"shot:ui_x12_glow", "1"}, {"set:crosshair.glow=false", "2"}, {"set:crosshair.blend=INVERT", "4"}, {"shot:ui_x13_invert", "1"}, {"set:crosshair.blend=NORMAL", "2"}, {"xhit", "1"}, {"shot:ui_x14_hit", "1"}, {"xcrit", "1"}, {"shot:ui_x15_crit", "1"}, {"set:crosshair.hitStyle=BURST", "6"}, {"xhit", "1"}, {"shot:ui_x16_hit_burst", "1"}, {"xkill", "3"}, {"shot:ui_x17_kill_red_x", "1"}, {"set:crosshair.killStyle=SKULL", "10"}, {"xkill", "3"}, {"shot:ui_x18_kill_skull", "1"}, {"set:crosshair.killStyle=RING_BURST", "10"}, {"xkill", "3"}, {"shot:ui_x19_kill_ring_burst", "1"}, {"set:crosshair.style=TRIANGLE", "6"}, {"set:crosshair.hitStyle=CLASSIC_X", "1"}, {"set:crosshair.killStyle=RED_X", "1"}, {"set:crosshair.hitSize=6", "1"}, {"set:crosshair.hitThickness=1.5", "1"}, {"xcrit", "1"}, {"shot:ui_x19b_triangle_crit", "1"}, {"set:crosshair.rx.block=true", "1"}, {"xforce:block=1", "8"}, {"shot:ui_x19c_triangle_blocking", "1"}, {"xhit", "1"}, {"shot:ui_x19d_triangle_blocking_hit", "1"}, {"xkill", "3"}, {"shot:ui_x19e_triangle_blocking_kill", "1"}, {"xforce:block=-1", "6"}, {"set:crosshair.style=CLASSIC", "4"}, {"set:crosshair.hitStyle=BURST", "1"}, {"set:crosshair.killStyle=RING_BURST", "10"}, {"xgive:bow", "10"}, {"set:crosshair.use.bow=OWN", "4"}, {"set:crosshair.style=DIAMOND", "6"}, {"xstate", "1"}, {"shot:ui_x20_bow_own_diamond", "1"}, {"xdraw:10", "2"}, {"xstate", "1"}, {"shot:ui_x21_aiming_half", "1"}, {"xdraw:30", "2"}, {"shot:ui_x22_aiming_full", "1"}, {"xundraw", "6"}, {"xzoom:true", "8"}, {"xstate", "1"}, {"shot:ui_x23_zoomed", "1"}, {"xzoom:false", "6"}, {"xgive:diamond_sword", "10"}, {"xedit:main", "2"}, {"xslow:10", "1"}, {"xsit:bow", "4"}, {"shot:ui_x23b_morph_to_bow", "1"}, {"xsit:", "30"}, {"xslow:1", "1"}, {"set:crosshair.rx.low=true", "1"}, {"xforce:low=1", "6"}, {"shot:ui_x24_low_health", "1"}, {"xforce:low=-1", "2"}, {"set:crosshair.rx.low=false", "1"}, {"view:1", "8"}, {"shot:ui_x25_third_person", "1"}, {"view:0", "4"}, {"f3:true", "6"}, {"shot:ui_x26_f3_vanilla_axes", "1"}, {"set:crosshair.f3=KEEP", "4"}, {"shot:ui_x27_f3_keep", "1"}, {"set:crosshair.f3=VANILLA", "2"}, {"f3:false", "4"}, {"set:crosshair.style=VANILLA", "6"}, {"xhit", "1"}, {"shot:ui_x28_vanilla_with_marker", "1"}, {"set:crosshair.style=CLASSIC", "4"}, {"xlegacyimage", "6"}, {"shot:ui_x29_old_image_is_classic", "1"}, {"set:crosshair.style=CLASSIC", "2"}, {"xwarn", "1"}, {"xstate", "1"}, {"xprofile:Classic", "2"}, {"set:crosshair.style=HEX", "2"}, {"xprofile:Hex", "2"}, {"xwm:true", "10"}, {"xkey", "14"}, {"xnotice", "1"}, {"shot:ui_x29e_island_profile_notice", "1"}, {"xwm:false", "2"}, {"xnext", "4"}, {"xstate", "1"}, {"xnext", "4"}, {"xstate", "1"}, {"xcode", "2"}, {"menu", "20"}, {"page", "30"}, {"tab:crosshair", "30"}, {"top", "20"}, {"shot:ui_x30_menu_top", "1"}, {"xbg:5", "2"}, {"xprev:0", "12"}, {"xprev:2", "3"}, {"shot:ui_x31_menu_preview_player", "1"}, {"xprev:0", "2"}, {"xbg:3", "2"}, {"xprev:7", "20"}, {"shot:ui_x32_menu_preview_bow_nether", "1"}, {"xbg:0", "2"}, {"scroll:200", "25"}, {"shot:ui_x33_menu_cards", "1"}, {"scroll:500", "25"}, {"shot:ui_x34_menu_options", "1"}, {"scroll:600", "25"}, {"shot:ui_x35_menu_more", "1"}, {"search:hit marker", "30"}, {"shot:ui_x36_search_hitmarker", "1"}, {"search:", "10"}, {"theme:LIGHT", "30"}, {"top", "20"}, {"shot:ui_x37_menu_light", "1"}, {"theme:DARK", "10"}, {"close", "10"}, {"report", "1"}};
    private static final String[][] SCOREBOARD_SCRIPT = new String[][]{{"xreset", "2"}, {"sbsetup", "4"}, {"report", "1"}, {"shot:ui_s01_off_vanilla", "1"}, {"set:scoreboard.enabled=true", "12"}, {"sbstate", "1"}, {"shot:ui_s02_themed", "1"}, {"set:scoreboard.titleStrip=false", "14"}, {"shot:ui_s02b_no_strip_underline", "1"}, {"set:scoreboard.titleUnderline=false", "14"}, {"sbstate", "1"}, {"shot:ui_s02c_no_strip_no_underline", "1"}, {"set:scoreboard.titleUnderline=true", "1"}, {"set:scoreboard.titleStrip=true", "14"}, {"set:scoreboard.style=VANILLA", "6"}, {"shot:ui_s03_vanilla_style_mod_font", "1"}, {"set:scoreboard.font=VANILLA", "4"}, {"shot:ui_s04_vanilla_style_vanilla_font", "1"}, {"set:scoreboard.style=THEMED", "2"}, {"set:scoreboard.font=MOD", "6"}, {"set:animationSpeed=0.5", "1"}, {"sbsuffix:2=\u00a7a13", "3"}, {"shot:ui_s05_kills_rolling", "1"}, {"wait", "12"}, {"shot:ui_s06_kills_13", "1"}, {"sbsuffix:6=\u00a7aJungle Temple", "3"}, {"shot:ui_s07_map_crossfading", "1"}, {"set:animationSpeed=1", "10"}, {"sbadd", "2"}, {"shot:ui_s08_line_sliding_in", "1"}, {"wait", "12"}, {"shot:ui_s09_line_added", "1"}, {"sbremove:20", "2"}, {"shot:ui_s10_line_going", "1"}, {"wait", "12"}, {"sbhide:Deaths: \u00a7c3", "2"}, {"shot:ui_s11_hiding_deaths", "1"}, {"wait", "12"}, {"sbstate", "1"}, {"shot:ui_s12_deaths_hidden", "1"}, {"sbsuffix:3=\u00a7c4", "6"}, {"shot:ui_s13_deaths_4_still_hidden", "1"}, {"set:scoreboard.hideBlank=true", "6"}, {"set:scoreboard.hideAddress=true", "12"}, {"shot:ui_s14_quick_rules", "1"}, {"set:scoreboard.hideContaining=coins", "12"}, {"shot:ui_s15_hide_containing_coins", "1"}, {"set:scoreboard.hideBlank=false", "1"}, {"set:scoreboard.hideAddress=false", "1"}, {"set:scoreboard.hideContaining=", "1"}, {"sbshow:Deaths: \u00a7c4", "12"}, {"set:scoreboard.numbers=false", "8"}, {"shot:ui_s16_no_numbers", "1"}, {"set:scoreboard.numbers=true", "1"}, {"set:scoreboard.numberColor=ACCENT", "2"}, {"set:scoreboard.titleAlign=LEFT", "2"}, {"set:scoreboard.align=CENTER", "8"}, {"shot:ui_s17_accent_numbers_left_title_centered_lines", "1"}, {"set:scoreboard.numberColor=RED", "1"}, {"set:scoreboard.titleAlign=CENTER", "1"}, {"set:scoreboard.align=LEFT", "1"}, {"set:scoreboard.background=false", "8"}, {"shot:ui_s18_no_background", "1"}, {"set:scoreboard.background=true", "2"}, {"set:scoreboard.scale=1.5", "8"}, {"shot:ui_s19_scale_1_5", "1"}, {"set:scoreboard.scale=1", "2"}, {"theme:LIGHT", "30"}, {"shot:ui_s20_light", "1"}, {"theme:LIQUID_GLASS", "30"}, {"shot:ui_s21_glass", "1"}, {"theme:DARK", "10"}, {"set:scoreboard.allServers=true", "1"}, {"sbhide:Map: \u00a7aJungle Temple", "4"}, {"sbstate", "1"}, {"sbshow:Map: \u00a7aJungle Temple", "2"}, {"set:scoreboard.allServers=false", "1"}, {"sbclear", "3"}, {"shot:ui_s22_fading_out", "1"}, {"wait", "20"}, {"sbsetup", "10"}, {"menu", "20"}, {"page", "30"}, {"tab:scoreboard", "30"}, {"top", "20"}, {"shot:ui_s30_menu_top", "1"}, {"sbprev:0", "3"}, {"shot:ui_s31_menu_preview_rolling", "1"}, {"reveal:scoreboard.lines", "30"}, {"shot:ui_s32_menu_lines_card", "1"}, {"reveal:scoreboard.scale", "30"}, {"shot:ui_s33_menu_options", "1"}, {"search:scoreboard", "30"}, {"shot:ui_s34_search_scoreboard", "1"}, {"search:", "10"}, {"close", "10"}, {"sbclear", "1"}, {"report", "1"}};
    private static final String[][] TAB_SCRIPT = new String[][]{{"xreset", "2"}, {"tbadd:12", "4"}, {"report", "1"}, {"tbhold:true", "10"}, {"shot:ui_t01_off_vanilla", "1"}, {"tbvanilla", "60"}, {"tbvanilla", "1"}, {"tbhold:false", "2"}, {"tbadd:80", "2"}, {"tbhold:true", "60"}, {"tbvanilla", "1"}, {"tbhold:false", "2"}, {"tbclear", "2"}, {"tbadd:12", "4"}, {"set:tab.enabled=true", "4"}, {"tbhold:true", "2"}, {"shot:ui_t02_opening", "1"}, {"wait", "10"}, {"tbstate", "1"}, {"shot:ui_t03_themed", "1"}, {"wait", "60"}, {"tbstate", "1"}, {"set:tab.ping=NUMBER", "6"}, {"shot:ui_t04_ping_number", "1"}, {"set:tab.ping=BOTH", "6"}, {"shot:ui_t05_ping_both", "1"}, {"set:tab.ping=BARS", "2"}, {"set:tab.heads=OFF", "6"}, {"shot:ui_t06_no_heads", "1"}, {"set:tab.heads=ALWAYS", "2"}, {"set:tab.headShape=SQUARE", "6"}, {"shot:ui_t07_square_heads", "1"}, {"set:tab.headShape=ROUNDED", "2"}, {"tbscores", "8"}, {"shot:ui_t08_scores", "1"}, {"tbjoin", "2"}, {"shot:ui_t09_join_sliding", "1"}, {"wait", "12"}, {"tbleave", "2"}, {"shot:ui_t10_leave_sliding", "1"}, {"wait", "12"}, {"set:tab.style=VANILLA", "6"}, {"shot:ui_t11_vanilla_style", "1"}, {"set:tab.font=VANILLA", "6"}, {"shot:ui_t12_vanilla_style_vanilla_font", "1"}, {"set:tab.style=THEMED", "2"}, {"set:tab.font=MOD", "2"}, {"tbheader", "8"}, {"shot:ui_t13_header_footer", "1"}, {"tbadd:80", "12"}, {"tbstate", "1"}, {"shot:ui_t14_80_players", "1"}, {"wait", "60"}, {"tbstate", "1"}, {"set:animationSpeed=0.5", "1"}, {"tbhold:false", "2"}, {"shot:ui_t15_closing", "1"}, {"wait", "10"}, {"tbstate", "1"}, {"set:animationSpeed=1", "1"}, {"theme:LIGHT", "30"}, {"tbhold:true", "12"}, {"shot:ui_t16_light", "1"}, {"tbhold:false", "4"}, {"theme:LIQUID_GLASS", "30"}, {"tbhold:true", "12"}, {"shot:ui_t17_glass", "1"}, {"tbhold:false", "4"}, {"theme:DARK", "10"}, {"tbclear", "2"}, {"menu", "20"}, {"page", "30"}, {"tab:tab", "30"}, {"top", "20"}, {"shot:ui_t30_menu_top", "1"}, {"tbprev:5", "20"}, {"shot:ui_t31_menu_crowd", "1"}, {"tbprev:5", "10"}, {"reveal:tab.heads", "30"}, {"shot:ui_t32_menu_options", "1"}, {"search:player list", "30"}, {"shot:ui_t33_search", "1"}, {"search:", "10"}, {"close", "10"}, {"report", "1"}};
    private static final String[][] CHAT_SCRIPT = new String[][]{{"xreset", "2"}, {"chclear", "2"}, {"chsetup", "4"}, {"report", "1"}, {"chopen:true", "12"}, {"shotkeep:ui_c01_off_vanilla_open", "1"}, {"chcost", "40"}, {"chcost", "1"}, {"chopen:false", "4"}, {"set:chat.enabled=true", "8"}, {"shotkeep:ui_c02_themed_closed", "1"}, {"set:animationSpeed=0.3", "1"}, {"chopen:true", "2"}, {"shotkeep:ui_c03_opening", "1"}, {"wait", "14"}, {"set:animationSpeed=1", "1"}, {"chtype:gg everyone", "3"}, {"shotkeep:ui_c04_open", "1"}, {"chtyping", "1"}, {"chtype:a long line that will not fit in the chat box's typing bar, so it scrolls sideways and fades where it is cut off ok", "4"}, {"chtyping", "1"}, {"shotkeep:ui_c04b_long_text_counter", "1"}, {"chtype:gg everyone", "2"}, {"chcaret:0.05", "2"}, {"chselect:2", "2"}, {"shotkeep:ui_c04c_selection", "1"}, {"chtype:", "1"}, {"chopen:false", "6"}, {"chhistoryadd:/fvtest history", "1"}, {"chopen:true", "10"}, {"chhistory:/fvtest history", "1"}, {"chtype:", "1"}, {"set:chat.typingBar=FULL_WIDTH", "2"}, {"chopen:false", "6"}, {"chopen:true", "10"}, {"chtype:gg everyone", "2"}, {"chtyping", "1"}, {"shotkeep:ui_c04d_full_width", "1"}, {"chtype:", "1"}, {"set:chat.typingBar=IN_BOX", "2"}, {"chopen:false", "6"}, {"chopen:true", "10"}, {"islandat:BOTTOM_LEFT", "25"}, {"chisland", "1"}, {"shotkeep:ui_c04e_island_above_row", "1"}, {"guiscale:2", "10"}, {"chopen:false", "6"}, {"chopen:true", "16"}, {"chisland", "1"}, {"chtyping", "1"}, {"shotkeep:ui_c04e2_island_lifted_gui2", "1"}, {"guiscale:restore", "10"}, {"chopen:false", "6"}, {"chopen:true", "14"}, {"islandat:restore", "6"}, {"set:chat.width=560", "2"}, {"set:chat.heightOpen=300", "10"}, {"chtyping", "1"}, {"chhit:/fvtest", "1"}, {"chhit:https://example.com/fv-test", "1"}, {"shotkeep:ui_c04f_wide_tall", "1"}, {"set:chat.width=320", "2"}, {"set:chat.heightOpen=180", "6"}, {"chstate", "1"}, {"chhit:/fvtest", "1"}, {"chhit:https://example.com/fv-test", "1"}, {"set:chat.font=VANILLA", "4"}, {"chhit:https://example.com/fv-test", "1"}, {"shotkeep:ui_c05_vanilla_font", "1"}, {"set:chat.background=BUBBLES", "4"}, {"chhit:https://example.com/fv-test", "1"}, {"shotkeep:ui_c06_bubbles_vanilla_font", "1"}, {"set:chat.font=MOD", "2"}, {"chscale:0.6", "6"}, {"chhit:https://example.com/fv-test", "1"}, {"chhit:/fvtest", "1"}, {"shotkeep:ui_c07_bubbles_scale_06", "1"}, {"chscale:1", "4"}, {"set:chat.background=NONE", "4"}, {"chhit:/fvtest", "1"}, {"shotkeep:ui_c08_none", "1"}, {"set:chat.background=PANEL", "2"}, {"set:chat.style=VANILLA", "4"}, {"chhit:/fvtest", "1"}, {"shotkeep:ui_c09_vanilla_style", "1"}, {"set:chat.style=THEMED", "4"}, {"set:animationSpeed=0.3", "1"}, {"chsay:<\u00a7aMossyMoth\u00a7r> anyone up for a duel?", "2"}, {"shotkeep:ui_c10_new_message_sliding", "1"}, {"wait", "14"}, {"set:animationSpeed=1", "1"}, {"chreplace:\u00a77Loading map\u2026 \u00a7e40%", "6"}, {"set:animationSpeed=0.3", "1"}, {"chreplace:\u00a77Loading map\u2026 \u00a7e80%", "2"}, {"shotkeep:ui_c11_replace_crossfade", "1"}, {"wait", "14"}, {"set:animationSpeed=1", "1"}, {"shotkeep:ui_c11b_replaced", "1"}, {"set:chat.timestamps=true", "2"}, {"set:chat.stack=true", "2"}, {"set:chat.mentions=true", "2"}, {"set:chat.newPill=true", "2"}, {"chrepeat", "1"}, {"chrepeat", "1"}, {"chrepeat", "6"}, {"chmention", "8"}, {"shotkeep:ui_c12_extras", "1"}, {"chstate", "1"}, {"chfill:24", "8"}, {"chscroll:6", "10"}, {"chstate", "1"}, {"shotkeep:ui_c12b_scrolled_up", "1"}, {"chfill:90", "8"}, {"chscroll:70", "16"}, {"chstate", "1"}, {"shotkeep:ui_c12c_scrolled_far_up", "1"}, {"chsay:<\u00a7bAuroraSky\u00a7r> did you see that?", "2"}, {"chsay:<\u00a7bAuroraSky\u00a7r> hello?", "10"}, {"chstate", "1"}, {"shotkeep:ui_c13_pill", "1"}, {"chpill", "10"}, {"chstate", "1"}, {"shotkeep:ui_c13b_after_pill", "1"}, {"chburst:40", "1"}, {"chstate", "1"}, {"shotkeep:ui_c14_burst", "1"}, {"wait", "6"}, {"set:chat.timestamps=false", "1"}, {"set:chat.stack=false", "1"}, {"set:chat.mentions=false", "1"}, {"chfill:100", "4"}, {"chcost", "60"}, {"chstate", "1"}, {"chcost", "1"}, {"chsettings:true", "8"}, {"shotkeep:ui_c15_settings_width_opacity_scale", "1"}, {"chsetup", "16"}, {"chhit:/fvtest", "1"}, {"chhit:https://example.com/fv-test", "1"}, {"chsettings:false", "4"}, {"chclear", "2"}, {"chsetup", "4"}, {"chlink", "6"}, {"shotkeep:ui_c16_link_prompt", "1"}, {"chopen:true", "8"}, {"set:animationSpeed=0.3", "1"}, {"chopen:false", "2"}, {"shotkeep:ui_c17_closing", "1"}, {"wait", "14"}, {"set:animationSpeed=1", "1"}, {"shotkeep:ui_c18_closed", "1"}, {"chsleep:true", "10"}, {"chtyping", "1"}, {"shotkeep:ui_c19_sleeping", "1"}, {"chsleep:false", "4"}, {"chopen:true", "8"}, {"theme:LIGHT", "30"}, {"shotkeep:ui_c20_light", "1"}, {"theme:LIQUID_GLASS", "30"}, {"shotkeep:ui_c21_glass", "1"}, {"theme:DARK", "10"}, {"chopen:false", "4"}, {"menu", "20"}, {"page", "30"}, {"tab:chat", "30"}, {"top", "20"}, {"shot:ui_c30_menu_top", "1"}, {"chprev:2", "4"}, {"shot:ui_c31_menu_burst", "1"}, {"chprev:3", "3"}, {"shot:ui_c32_menu_replace", "1"}, {"reveal:chat.timestamps", "30"}, {"shot:ui_c33_menu_options", "1"}, {"search:timestamps", "30"}, {"shot:ui_c34_search", "1"}, {"search:", "10"}, {"close", "10"}, {"report", "1"}};
    private static final String[][] NAMETAG_SCRIPT = new String[][]{{"xreset", "2"}, {"aim:0,4", "4"}, {"ntsetup", "10"}, {"report", "1"}, {"shot:ui_n01_off_vanilla", "1"}, {"set:nametag.enabled=true", "8"}, {"ntstate", "1"}, {"shot:ui_n02_rounded_mod_font", "1"}, {"xwm:true", "10"}, {"wmset:glint=true", "2"}, {"glint:0.5", "4"}, {"shot:ui_n02b_island_look_glint", "1"}, {"glint:NaN", "1"}, {"wmset:glint=false", "1"}, {"xwm:false", "4"}, {"set:nametag.look=CUSTOM", "4"}, {"set:nametag.border=true", "4"}, {"shot:ui_n02c_custom_look_border", "1"}, {"set:nametag.border=false", "1"}, {"set:nametag.look=SAME", "4"}, {"set:nametag.shape=VANILLA", "4"}, {"shot:ui_n03_vanilla_shape", "1"}, {"set:nametag.shape=ROUNDED", "2"}, {"set:nametag.font=VANILLA", "4"}, {"shot:ui_n04_vanilla_font", "1"}, {"set:nametag.font=MOD", "2"}, {"ntscore:true", "2"}, {"set:nametag.size=200", "4"}, {"shot:ui_n05_size_200_score_below", "1"}, {"set:nametag.size=100", "2"}, {"set:nametag.outline=true", "2"}, {"set:nametag.shadow=true", "4"}, {"shot:ui_n06_outline_shadow", "1"}, {"set:nametag.outline=false", "1"}, {"set:nametag.shadow=false", "1"}, {"ntscore:false", "2"}, {"set:nametag.othersBackground=false", "4"}, {"shot:ui_n07_no_background", "1"}, {"set:nametag.othersBackground=true", "2"}, {"ntwall:true", "6"}, {"shot:ui_n08_wall_see_through", "1"}, {"set:nametag.enabled=false", "4"}, {"shot:ui_n09_wall_vanilla", "1"}, {"set:nametag.enabled=true", "4"}, {"ntwall:false", "4"}, {"set:nametag.holograms=THEMED", "4"}, {"shot:ui_n10_holograms_themed", "1"}, {"set:nametag.glow=EVERYONE", "20"}, {"shot:ui_n11_glow_everyone", "1"}, {"set:nametag.outline=true", "1"}, {"ntshaders:true", "4"}, {"shot:ui_n11b_as_with_a_shader_pack", "1"}, {"ntshaders:null", "2"}, {"set:nametag.outline=false", "1"}, {"set:nametag.showOwn=true", "2"}, {"view:1", "8"}, {"set:nametag.glow=MINE", "2"}, {"set:nametag.nameColor=GRADIENT", "2"}, {"set:nametag.colorCount=3", "16"}, {"shot:ui_n12_mine_gradient_glow", "1"}, {"set:nametag.nameColor=ANIMATED", "10"}, {"shot:ui_n13_mine_animated", "1"}, {"view:2", "8"}, {"aim:0,35", "6"}, {"shot:ui_n13b_front_view_looking_down", "1"}, {"aim:0,-30", "6"}, {"shot:ui_n13c_front_view_looking_up", "1"}, {"view:1", "4"}, {"aim:0,35", "6"}, {"shot:ui_n13d_back_view_looking_down", "1"}, {"aim:0,4", "4"}, {"set:nametag.shadow=true", "6"}, {"shot:ui_n13e_mine_shadow", "1"}, {"wait", "2"}, {"shot:ui_n13f_mine_shadow_next", "1"}, {"set:nametag.shadow=false", "1"}, {"set:nametag.nameColor=CHROMA", "6"}, {"set:nametag.shimmer=true", "4"}, {"shot:ui_n14_mine_chroma_shimmer", "1"}, {"set:nametag.glow=OFF", "1"}, {"set:nametag.shimmer=false", "1"}, {"view:0", "4"}, {"set:nametag.nameColor=GRADIENT", "1"}, {"set:nametag.alsoTabChat=true", "1"}, {"set:tab.enabled=true", "1"}, {"set:chat.enabled=true", "1"}, {"chsay:<\u00a7aMossyMoth\u00a7r> hi there!", "1"}, {"ntsaymine", "2"}, {"tbadd:6", "2"}, {"tbhold:true", "12"}, {"shotkeep:ui_n15_tab_and_chat_colors", "1"}, {"tbhold:false", "4"}, {"tbclear", "2"}, {"set:tab.enabled=false", "1"}, {"set:chat.enabled=false", "1"}, {"set:nametag.alsoTabChat=false", "1"}, {"set:nametag.nameColor=VANILLA", "1"}, {"set:nametag.showOwn=false", "1"}, {"f1:true", "6"}, {"shot:ui_n16_f1_hides_names", "1"}, {"f1:false", "4"}, {"theme:LIGHT", "30"}, {"shot:ui_n17_light", "1"}, {"theme:LIQUID_GLASS", "30"}, {"shot:ui_n18_glass", "1"}, {"theme:DARK", "10"}, {"ntcrowd:40", "20"}, {"shot:ui_n19_crowd_40", "1"}, {"ntcost", "60"}, {"ntcost", "1"}, {"ntprobe", "100"}, {"ntprobe", "1"}, {"set:nametag.enabled=false", "20"}, {"ntprobe", "100"}, {"ntprobe", "1"}, {"set:nametag.enabled=true", "20"}, {"ntprobe", "100"}, {"ntprobe", "1"}, {"set:nametag.glow=EVERYONE", "40"}, {"ntcost", "60"}, {"ntcost", "1"}, {"shot:ui_n20_crowd_40_glow", "1"}, {"set:nametag.glow=OFF", "1"}, {"set:nametag.font=VANILLA", "4"}, {"ntcost", "60"}, {"ntcost", "1"}, {"set:nametag.font=MOD", "1"}, {"ntclear", "2"}, {"menu", "20"}, {"page", "30"}, {"tab:nametag", "30"}, {"top", "20"}, {"shot:ui_n30_menu_top", "1"}, {"ntprev:0", "4"}, {"shot:ui_n31_menu_behind_wall", "1"}, {"ntprev:0", "1"}, {"ntprev:1", "2"}, {"ntprev:3", "4"}, {"shot:ui_n32_menu_sneak_score", "1"}, {"ntprev:1", "1"}, {"ntprev:3", "1"}, {"ntprev:2", "4"}, {"shot:ui_n33_menu_far", "1"}, {"ntprev:2", "1"}, {"ntprev:2", "1"}, {"reveal:nametag.look", "30"}, {"shot:ui_n34a_menu_look", "1"}, {"reveal:nametag.glow", "30"}, {"shot:ui_n34_menu_options", "1"}, {"search:name tag", "30"}, {"shot:ui_n35_search", "1"}, {"search:", "10"}, {"close", "10"}, {"report", "1"}};
    private static final String[][] ITEMHUD_SCRIPT = new String[][]{{"xreset", "2"}, {"ihsetup", "30"}, {"aim:0,30", "4"}, {"report", "1"}, {"shot:ui_i01_off_vanilla", "1"}, {"ihprobe", "80"}, {"ihprobe", "1"}, {"set:itemhud.enabled=true", "10"}, {"ihstate", "1"}, {"shot:ui_i02_themed", "1"}, {"ihprobe", "80"}, {"ihprobe", "1"}, {"set:itemhud.style=VANILLA", "4"}, {"shot:ui_i03_vanilla_hotbar_themed_icons", "1"}, {"set:itemhud.icons=VANILLA", "4"}, {"shot:ui_i04_vanilla_icons", "1"}, {"set:itemhud.style=THEMED", "1"}, {"set:itemhud.icons=THEMED", "2"}, {"set:itemhud.icons=BARS", "4"}, {"ihdamage", "3"}, {"shot:ui_i05_bars_damage_trail", "1"}, {"wait", "20"}, {"ihheal", "8"}, {"shot:ui_i05b_bars_healed", "1"}, {"set:itemhud.icons=THEMED", "2"}, {"set:itemhud.layout=CENTERED", "12"}, {"ihstate", "1"}, {"shot:ui_i06_centered", "1"}, {"set:itemhud.hideHunger=true", "12"}, {"ihstate", "1"}, {"shot:ui_i07_centered_no_hunger", "1"}, {"set:itemhud.hideHunger=false", "2"}, {"set:itemhud.layout=VANILLA", "12"}, {"set:itemhud.hideXp=true", "12"}, {"ihstate", "1"}, {"shot:ui_i08_no_xp_hearts_dropped", "1"}, {"set:itemhud.hideXp=false", "2"}, {"set:itemhud.hideHearts=true", "12"}, {"ihstate", "1"}, {"shot:ui_i09_no_hearts_armor_dropped", "1"}, {"set:itemhud.hideHearts=false", "8"}, {"ihdamage", "2"}, {"shot:ui_i10_damage_flash", "1"}, {"wait", "20"}, {"iheffect:absorption", "8"}, {"iheffect:regeneration", "6"}, {"shot:ui_i11_absorption_regen", "1"}, {"ihclear", "2"}, {"iheffect:poison", "8"}, {"shot:ui_i12_poison", "1"}, {"ihclear", "2"}, {"iheffect:wither", "8"}, {"shot:ui_i13_wither", "1"}, {"ihclear", "2"}, {"iheffect:hunger", "8"}, {"shot:ui_i14_hunger_effect", "1"}, {"ihclear", "2"}, {"ihheal", "8"}, {"ihwater:true", "50"}, {"shot:ui_i15_under_water", "1"}, {"ihwater:false", "10"}, {"set:animationSpeed=0.3", "1"}, {"ihslot:3", "2"}, {"shot:ui_i16_selection_gliding", "1"}, {"wait", "10"}, {"shot:ui_i17_item_name_pill", "1"}, {"ihslot:8", "10"}, {"ihslot:0", "2"}, {"ihstate", "1"}, {"shot:ui_i18_wrapping_9_to_1", "1"}, {"wait", "10"}, {"set:animationSpeed=1", "1"}, {"ihgive", "2"}, {"shot:ui_i19_pickup_pop", "1"}, {"ihlevel", "3"}, {"shot:ui_i20_level_up_sparkle", "1"}, {"wait", "10"}, {"set:itemhud.heartShape=HEXAGON", "1"}, {"set:itemhud.foodShape=CIRCLE", "1"}, {"set:itemhud.armorShape=CHESTPLATE", "1"}, {"set:itemhud.heartColor=ACCENT", "8"}, {"shot:ui_i21_shapes_accent", "1"}, {"set:itemhud.heartShape=HEART", "1"}, {"set:itemhud.foodShape=DRUMSTICK", "1"}, {"set:itemhud.armorShape=SHIELD", "1"}, {"set:itemhud.heartColor=CLASSIC", "2"}, {"theme:LIGHT", "30"}, {"shot:ui_i22_light", "1"}, {"theme:LIQUID_GLASS", "30"}, {"shot:ui_i23_glass", "1"}, {"theme:DARK", "10"}, {"set:itemhud.foodShape=BOLT", "1"}, {"set:itemhud.heartShape=SQUARE", "1"}, {"set:itemhud.armorShape=CHESTPLATE", "1"}, {"set:itemhud.heartColor=SLOT", "1"}, {"set:itemhud.heartSlot={\"mode\":\"GRADIENT\",\"a\":\"#FF2D6F\",\"b\":\"#B44DFF\"}", "1"}, {"set:itemhud.foodColor=SLOT", "1"}, {"set:itemhud.foodSlot={\"mode\":\"STATIC\",\"a\":\"#5AD8FF\"}", "1"}, {"set:itemhud.armorColor=ACCENT", "8"}, {"shot:ui_i24_slots_bolt_square_chest", "1"}, {"set:itemhud.icons=BARS", "8"}, {"shot:ui_i25_bars_slots", "1"}, {"set:itemhud.icons=THEMED", "1"}, {"set:itemhud.iconGlow=false", "4"}, {"shot:ui_i26_no_glow", "1"}, {"set:itemhud.iconGlow=true", "1"}, {"set:itemhud.heartShape=HEART", "1"}, {"set:itemhud.foodShape=DRUMSTICK", "1"}, {"set:itemhud.armorShape=SHIELD", "1"}, {"set:itemhud.heartColor=CLASSIC", "1"}, {"set:itemhud.foodColor=CLASSIC", "1"}, {"set:itemhud.armorColor=CLASSIC", "2"}, {"ihprobe", "80"}, {"ihprobe", "1"}, {"ihstate", "1"}, {"menu", "20"}, {"page", "30"}, {"tab:itemhud", "30"}, {"top", "20"}, {"shot:ui_i30_menu_top", "1"}, {"ihprev:0", "3"}, {"ihprev:2", "6"}, {"shot:ui_i31_menu_damage_absorption", "1"}, {"ihprev:7", "4"}, {"ihprev:8", "10"}, {"shot:ui_i32_menu_level_water", "1"}, {"ihprev:8", "1"}, {"ihprev:9", "6"}, {"shot:ui_i33_menu_ride", "1"}, {"ihprev:9", "1"}, {"reveal:itemhud.icons", "30"}, {"shot:ui_i34_menu_options", "1"}, {"search:hotbar", "30"}, {"shot:ui_i35_search", "1"}, {"search:", "10"}, {"close", "10"}, {"ihend", "4"}, {"report", "1"}};
    private static final String[][] MOVEHUD_SCRIPT = new String[][]{{"xreset", "2"}, {"mhresetall", "2"}, {"sbclear", "2"}, {"ihsetup", "30"}, {"aim:0,30", "4"}, {"chsetup", "4"}, {"set:scoreboard.enabled=true", "2"}, {"set:chat.enabled=true", "2"}, {"set:itemhud.enabled=true", "2"}, {"xwm:true", "10"}, {"report", "1"}, {"mhopen", "30"}, {"mhstate", "1"}, {"shotkeep:ui_m01_editor_sample_board", "1"}, {"sbsetup", "24"}, {"mhstate", "1"}, {"shotkeep:ui_m02_editor", "1"}, {"mhpress:scoreboard:0.5,0.3", "2"}, {"mhmoveto:1,60", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m03_drag_snapped_left", "1"}, {"mhrelease", "10"}, {"mhpos", "1"}, {"mhpress:scoreboard:0.5,0.3", "2"}, {"mhmovefree:1,60", "4"}, {"mhstate", "1"}, {"mhrelease", "6"}, {"mhpos", "1"}, {"mhscroll:scoreboard:4", "10"}, {"mhstate", "1"}, {"shotkeep:ui_m04_scoreboard_bigger", "1"}, {"mhpress:chat:0.5,0.5", "2"}, {"mhmoveto:c,c", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m05_chat_centered_guides", "1"}, {"mhrelease", "8"}, {"mhscroll:chat:-2", "8"}, {"mhpos", "1"}, {"mhresize:chat:right:60,0", "6"}, {"mhresize:chat:top:0,-30", "6"}, {"mhstate", "1"}, {"shotkeep:ui_m05b_chat_resized", "1"}, {"mhresize:chat:corner:-40,40", "6"}, {"mhpos", "1"}, {"mhpress:chat:0.12,0.5", "2"}, {"mhmoveto:-1,-1", "4"}, {"mhrelease", "8"}, {"mhpress:itemhud:0.5,0.8", "2"}, {"mhmoveto:0,-40", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m06_itemhud_raised", "1"}, {"mhrelease", "8"}, {"ihstate", "1"}, {"mhscroll:itemhud:2", "8"}, {"ihstate", "1"}, {"mhpos", "1"}, {"mhpress:bars:0.5,0.5", "2"}, {"mhmoveto:6,-6", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m06b_bars_dragged", "1"}, {"mhrelease", "8"}, {"ihstate", "1"}, {"mhscroll:bars:3", "8"}, {"mhstate", "1"}, {"shotkeep:ui_m06c_bars_bigger", "1"}, {"ihstate", "1"}, {"mhpos", "1"}, {"mhpress:island:0.5,0.5", "2"}, {"mhmoveto:-12,-12", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m07_island_places", "1"}, {"mhrelease", "30"}, {"mhstate", "1"}, {"shotkeep:ui_m08_island_bottom_right", "1"}, {"mhscroll:island:-2", "10"}, {"mhpress:island:0.5,0.5", "2"}, {"mhmoveto:-12,4", "4"}, {"mhrelease", "30"}, {"mhpress:scoreboard:0.5,0.1", "2"}, {"mhmovefree:-2,2", "4"}, {"mhstate", "1"}, {"shotkeep:ui_m09_scoreboard_over_island", "1"}, {"mhrelease", "30"}, {"mhstate", "1"}, {"shotkeep:ui_m10_scoreboard_below_island", "1"}, {"mhpos", "1"}, {"guiscale:2", "12"}, {"mhstate", "1"}, {"shotkeep:ui_m11_gui_scale_2", "1"}, {"guiscale:restore", "12"}, {"mhstate", "1"}, {"winsize:1280x720", "20"}, {"mhstate", "1"}, {"shotkeep:ui_m11b_window_1280x720", "1"}, {"winsize:restore", "20"}, {"mhstate", "1"}, {"mhdone", "12"}, {"mhsaved", "1"}, {"mhactionbar", "4"}, {"shotkeep:ui_m12_in_game_action_bar_above", "1"}, {"set:itemhud.itemName=false", "1"}, {"ihslot:3", "4"}, {"shotkeep:ui_m12b_vanilla_item_name_above", "1"}, {"set:itemhud.itemName=true", "1"}, {"ihslot:0", "2"}, {"chopen:true", "12"}, {"chstate", "1"}, {"shotkeep:ui_m13_chat_open_lifted", "1"}, {"chhit:/fvtest", "1"}, {"chopen:false", "8"}, {"mhopen", "20"}, {"mhreset:scoreboard", "2"}, {"mhreset:chat", "2"}, {"mhreset:itemhud", "2"}, {"mhreset:bars", "2"}, {"mhreset:island", "30"}, {"mhstate", "1"}, {"mhpos", "1"}, {"shotkeep:ui_m14_all_reset", "1"}, {"mhdone", "10"}, {"menu", "20"}, {"page", "30"}, {"top", "20"}, {"shotkeep:ui_m15_menu_button", "1"}, {"mhfrommenu", "20"}, {"mhdone", "30"}, {"shotkeep:ui_m16_back_in_menu", "1"}, {"close", "10"}, {"sbclear", "2"}, {"ihend", "4"}, {"report", "1"}};
    private static final String[][] INTEGRATION_SCRIPT = new String[][]{{"xreset", "2"}, {"mhresetall", "2"}, {"intcleanup", "1"}, {"report", "1"}, {"intexport", "1"}, {"set:crosshair.enabled=true", "1"}, {"set:scoreboard.enabled=true", "1"}, {"set:chat.enabled=true", "1"}, {"xwm:true", "10"}, {"sbsetup", "4"}, {"chsetup", "4"}, {"chopen:true", "8"}, {"intquick", "16"}, {"shotkeep:ui_g01_island_ui_chip", "1"}, {"intchip", "12"}, {"shotkeep:ui_g02_ui_chip_off_vanilla", "1"}, {"intchip", "12"}, {"shotkeep:ui_g03_ui_chip_on_again", "1"}, {"chopen:false", "6"}, {"sbclear", "2"}, {"intpreset", "10"}, {"xwarn", "1"}, {"shot:ui_g04_preset_loaded", "1"}, {"intcode", "2"}, {"menu", "20"}, {"page", "30"}, {"intsearch", "4"}, {"search:reticle", "30"}, {"shot:ui_g05_search_reticle", "1"}, {"search:move hud", "30"}, {"shot:ui_g06_search_move_hud", "1"}, {"search:", "10"}, {"close", "10"}, {"xwm:true", "10"}, {"intisland", "1"}, {"intminimize:on", "60"}, {"intminimize:off", "3"}, {"intisland", "1"}, {"shot:ui_g10_island_after_minimize", "1"}, {"wait", "30"}, {"intisland", "1"}, {"shot:ui_g10b_island_a_bit_later", "1"}, {"set:tab.enabled=true", "1"}, {"intlaby:-,true,true", "4"}, {"sbsetup", "8"}, {"intlabystate", "1"}, {"shot:ui_g07_laby_scoreboard_steps_aside", "1"}, {"menu", "20"}, {"page", "30"}, {"tab:scoreboard", "30"}, {"top", "20"}, {"shot:ui_g08_laby_scoreboard_notice", "1"}, {"tab:tab", "30"}, {"top", "20"}, {"shot:ui_g09_laby_tab_notice", "1"}, {"close", "10"}, {"intlaby:-,-,-", "4"}, {"intlabystate", "1"}, {"sbclear", "2"}, {"set:tab.enabled=false", "1"}, {"intcleanup", "1"}, {"xreset", "2"}, {"mhresetall", "2"}, {"report", "1"}};
    private static final boolean INTEGRATION = "ui_integration".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean MOVEHUD = "ui_movehud".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean ITEMHUD = "ui_itemhud".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean NAMETAG = "ui_nametag".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean CHAT = "ui_chat".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean TAB = "ui_tab".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean CROSSHAIR = "ui_crosshair".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static final boolean SCOREBOARD = "ui_scoreboard".equals(System.getProperty("furiahsvisuals.selftest.only"));
    private static int step;
    private static WaterMarkModule.Anchor islandBefore;
    private static boolean islandWasOn;

    private UiSelfTest() {
    }

    private static boolean crosshair(Minecraft mc, UiModule u, String action) {
        CrosshairElement x = u.crosshair();
        ScoreboardElement sb = u.scoreboard();
        TabElement tb = u.tab();
        ChatElement ch = u.chat();
        if (action.equals("wait")) {
            return true;
        }
        if (action.equals("chclear")) {
            mc.field_71456_v.func_146158_b().func_146231_a();
        } else if (action.equals("chsetup")) {
            UiChatTest.setup();
        } else if (action.startsWith("chopen:")) {
            UiChatTest.open(Boolean.parseBoolean(action.substring(7)));
        } else if (action.startsWith("chsay:")) {
            UiChatTest.say(action.substring(6));
        } else if (action.startsWith("chreplace:")) {
            UiChatTest.replace(action.substring(10));
        } else if (action.equals("chrepeat")) {
            UiChatTest.say("\u00a7cYou can't place blocks here.");
        } else if (action.equals("chmention")) {
            UiChatTest.mention();
        } else if (action.startsWith("chburst:")) {
            long t0 = System.nanoTime();
            UiChatTest.burst(Integer.parseInt(action.substring(8)), "Burst line");
            SelfTest.report("chat burst printed in " + String.format("%.2f ms", (double)(System.nanoTime() - t0) / 1000000.0));
        } else if (action.startsWith("chfill:")) {
            UiChatTest.burst(Integer.parseInt(action.substring(7)), "History line");
        } else if (action.startsWith("chscroll:")) {
            mc.field_71456_v.func_146158_b().func_146229_b(Integer.parseInt(action.substring(9)));
        } else if (action.equals("chpill")) {
            int[] p = ch.pillPointForTest();
            SelfTest.report("chat pill: " + (p == null ? "not showing" : "at " + p[0] + ", " + p[1] + ", clicked"));
            if (p != null) {
                ch.clickPillForTest();
            }
        } else if (action.startsWith("chhit:")) {
            SelfTest.report("chat hit " + UiChatTest.hit(ch, action.substring(6)));
        } else if (action.equals("chlink")) {
            SelfTest.report("chat link click: " + UiChatTest.link(ch));
        } else if (action.startsWith("chsettings:")) {
            UiChatTest.settings(Boolean.parseBoolean(action.substring(11)));
        } else if (action.startsWith("chscale:")) {
            UiChatTest.scale(Float.parseFloat(action.substring(8)));
        } else if (action.startsWith("chsleep:")) {
            UiChatTest.sleep(Boolean.parseBoolean(action.substring(8)));
        } else if (action.startsWith("chtype:")) {
            UiChatTest.type(action.substring(7));
        } else if (action.equals("chtyping")) {
            SelfTest.report("chat: " + ch.typingForTest());
        } else if (action.startsWith("chcaret:")) {
            SelfTest.report("chat caret: " + UiChatTest.caret(Float.parseFloat(action.substring(8))));
        } else if (action.startsWith("chselect:")) {
            SelfTest.report("chat selection: " + UiChatTest.select(Integer.parseInt(action.substring(9))));
        } else if (action.startsWith("chhistoryadd:")) {
            UiChatTest.addHistory(action.substring(13));
        } else if (action.startsWith("chhistory:")) {
            SelfTest.report("chat history: " + UiChatTest.historyUp(action.substring(10)));
        } else if (action.equals("chisland")) {
            SelfTest.report("chat and island: " + UiChatTest.island(ch));
        } else if (action.startsWith("islandat:")) {
            WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
            String v = action.substring(9);
            if (v.equals("restore")) {
                if (islandBefore != null) {
                    wm.setIslandAnchor(islandBefore);
                    wm.setEnabled(islandWasOn);
                    islandBefore = null;
                }
            } else {
                if (islandBefore == null) {
                    islandBefore = wm.islandAnchor();
                    islandWasOn = wm.isEnabled();
                }
                wm.setEnabled(true);
                wm.setIslandAnchor(WaterMarkModule.Anchor.valueOf(v));
            }
        } else if (action.equals("ntsetup")) {
            UiNametagTest.setup(mc);
        } else if (action.startsWith("ntcrowd:")) {
            UiNametagTest.crowd(mc, Integer.parseInt(action.substring(8)));
        } else if (action.startsWith("ntwall:")) {
            UiNametagTest.wall(mc, Boolean.parseBoolean(action.substring(7)));
        } else if (action.startsWith("ntscore:")) {
            UiNametagTest.score(Boolean.parseBoolean(action.substring(8)));
        } else if (action.equals("ntclear")) {
            UiNametagTest.clear(mc);
        } else if (action.equals("ntstate")) {
            SelfTest.report("nametag: " + u.nametag().stateForTest());
        } else if (action.equals("ntcost")) {
            SelfTest.report("nametag: all names together cost " + u.nametag().frameCostForTest() + "; " + u.nametag().stateForTest());
        } else if (action.equals("ntprobe")) {
            NameCostProbe.register();
            SelfTest.report("names (timed around each entity's name, Nametag " + (u.nametag().active() ? "on" : "off: vanilla's") + "): " + NameCostProbe.take());
        } else if (action.startsWith("ntprev:")) {
            u.nametag().previewTestForTest(Integer.parseInt(action.substring(7)));
        } else if (action.equals("ihsetup")) {
            UiItemHudTest.setup(mc);
        } else if (action.equals("ihdamage")) {
            UiItemHudTest.damage(mc);
        } else if (action.equals("ihheal")) {
            UiItemHudTest.heal(mc);
        } else if (action.startsWith("iheffect:")) {
            UiItemHudTest.effect(mc, action.substring(9));
        } else if (action.equals("ihclear")) {
            UiItemHudTest.clear(mc);
        } else if (action.startsWith("ihwater:")) {
            UiItemHudTest.water(mc, Boolean.parseBoolean(action.substring(8)));
        } else if (action.equals("ihgive")) {
            UiItemHudTest.give(mc);
        } else if (action.equals("ihlevel")) {
            UiItemHudTest.level(mc);
        } else if (action.startsWith("ihslot:")) {
            mc.field_71439_g.field_71071_by.field_70461_c = Integer.parseInt(action.substring(7));
        } else if (action.equals("ihstate")) {
            SelfTest.report("item hud: " + u.itemHud().stateForTest() + "; Forge's left/right heights at the end of the HUD: " + ItemHudElement.forgeHeightsForTest());
        } else if (action.equals("ihprobe")) {
            HudCostProbe.register();
            SelfTest.report("hotbar and bars (timed around each part, Item HUD " + (u.itemHud().on() ? "on" : "off: vanilla's") + "): " + HudCostProbe.take());
        } else if (action.equals("ihend")) {
            UiItemHudTest.end(mc);
        } else if (action.startsWith("ihprev:")) {
            u.itemHud().previewTestForTest(Integer.parseInt(action.substring(7)));
        } else if (action.startsWith("ntshaders:")) {
            String v = action.substring(10);
            OptiFineCompat.shadersForTest("null".equals(v) ? null : Boolean.valueOf(v));
        } else if (action.equals("ntsaymine")) {
            UiChatTest.say("<" + mc.field_71439_g.func_70005_c_() + "> my name in my colors");
        } else if (action.startsWith("f1:")) {
            mc.field_71474_y.field_74319_N = Boolean.parseBoolean(action.substring(3));
        } else if (action.equals("chcost")) {
            SelfTest.report("chat: drawing it costs " + u.chatCostForTest() + " (Chat mini section " + (ch.active() ? "on" : "off: vanilla's") + ")");
        } else if (action.equals("chstate")) {
            SelfTest.report("chat: " + ch.stateForTest());
        } else if (action.startsWith("chprev:")) {
            ch.previewTestForTest(Integer.parseInt(action.substring(7)));
        } else if (action.startsWith("shotkeep:")) {
            SelfTest.screenshotKeepChat(mc, action.substring(9));
        } else if (action.startsWith("tbadd:")) {
            UiTabTest.add(Integer.parseInt(action.substring(6)));
        } else if (action.equals("tbjoin")) {
            UiTabTest.join();
        } else if (action.equals("tbleave")) {
            UiTabTest.leave();
        } else if (action.equals("tbscores")) {
            UiTabTest.scores();
        } else if (action.equals("tbheader")) {
            UiTabTest.header();
        } else if (action.startsWith("tbhold:")) {
            UiTabTest.hold(Boolean.parseBoolean(action.substring(7)));
        } else if (action.equals("tbclear")) {
            UiTabTest.clear();
        } else if (action.startsWith("tbprev:")) {
            tb.previewTestForTest(Integer.parseInt(action.substring(7)));
        } else if (action.equals("tbstate")) {
            SelfTest.report("tab: " + tb.stateForTest());
        } else if (action.equals("tbvanilla")) {
            SelfTest.report("tab: vanilla's own list costs " + u.vanillaListCostForTest());
        } else if (action.equals("sbsetup")) {
            UiScoreboardTest.setup();
        } else if (action.startsWith("sbsuffix:")) {
            String[] kv = action.substring(9).split("=", 2);
            UiScoreboardTest.suffix(Integer.parseInt(kv[0]), kv[1]);
        } else if (action.equals("sbadd")) {
            UiScoreboardTest.add("\u00a7dEvent: ", "\u00a7fDouble Coins", 8);
        } else if (action.startsWith("sbremove:")) {
            UiScoreboardTest.remove(Integer.parseInt(action.substring(9)));
        } else if (action.equals("sbclear")) {
            UiScoreboardTest.clear();
        } else if (action.startsWith("sbhide:")) {
            sb.hideForTest(UiScoreboardTest.title(), action.substring(7), true);
        } else if (action.startsWith("sbshow:")) {
            sb.hideForTest(UiScoreboardTest.title(), action.substring(7), false);
        } else if (action.startsWith("sbprev:")) {
            sb.previewTestForTest(Integer.parseInt(action.substring(7)));
        } else if (action.equals("sbstate")) {
            SelfTest.report("scoreboard: " + sb.stateForTest());
        } else if (action.equals("xreset")) {
            u.resetToDefaults();
            x.situationForTest("");
            x.zoomForTest(false);
        } else if (action.startsWith("xgive:")) {
            SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.0 minecraft:" + action.substring(6));
            mc.field_71439_g.field_71071_by.field_70461_c = 0;
        } else if (action.startsWith("xdraw:")) {
            ItemStack held = mc.field_71439_g.func_70694_bm();
            if (held != null) {
                KeyBinding.func_74510_a((int)mc.field_71474_y.field_74313_G.func_151463_i(), (boolean)true);
                mc.field_71439_g.func_71008_a(held, held.func_77988_m() - Integer.parseInt(action.substring(6)));
            }
        } else if (action.equals("xundraw")) {
            mc.field_71439_g.func_71041_bz();
            KeyBinding.func_74510_a((int)mc.field_71474_y.field_74313_G.func_151463_i(), (boolean)false);
        } else if (action.startsWith("xedit:")) {
            x.editForTest(action.substring(6));
        } else if (action.startsWith("xsit:")) {
            x.situationForTest(action.substring(5));
        } else if (action.startsWith("xzoom:")) {
            x.zoomForTest(Boolean.parseBoolean(action.substring(6)));
        } else if (action.startsWith("xforce:")) {
            String[] kv = action.substring(7).split("=", 2);
            x.forceForTest(kv[0], Float.parseFloat(kv[1]));
        } else if (action.equals("xhit") || action.equals("xcrit") || action.equals("xkill")) {
            x.markerForTest(action.substring(1));
        } else if (action.startsWith("xprofile:")) {
            SelfTest.report("crosshair profile: " + x.saveProfileForTest(action.substring(9)) + "; " + x.profilesForTest());
        } else if (action.equals("xnext")) {
            SelfTest.report("crosshair next profile: " + x.nextProfileForTest() + "; main style " + x.defValueForTest("main", "style"));
        } else if (action.equals("xcode")) {
            String code = x.codeForTest();
            x.editForTest("main");
            String before = x.defValueForTest("main", "size") + " " + x.defValueForTest("main", "style");
            u.setForTest("crosshair.size", "17");
            u.setForTest("crosshair.style", "PULSE");
            String changed = x.defValueForTest("main", "size") + " " + x.defValueForTest("main", "style");
            String msg = x.importCodeForTest(code);
            String after = x.defValueForTest("main", "size") + " " + x.defValueForTest("main", "style");
            SelfTest.report("crosshair code: " + code.length() + " chars (" + code.substring(0, Math.min(40, code.length())) + "...); " + msg + "; main " + before + " -> changed " + changed + " -> loaded " + after + (before.equals(after) ? " (same: OK)" : " (DIFFERENT)"));
            SelfTest.report("crosshair code, broken: " + x.importCodeForTest(code.substring(0, code.length() / 2)));
            SelfTest.report("crosshair code, not one: " + x.importCodeForTest("hello"));
        } else if (action.startsWith("xbg:")) {
            x.previewBackgroundForTest(Integer.parseInt(action.substring(4)));
        } else if (action.startsWith("xprev:")) {
            x.previewTestForTest(Integer.parseInt(action.substring(6)));
        } else if (action.startsWith("view:")) {
            mc.field_71474_y.field_74320_O = Integer.parseInt(action.substring(5));
        } else if (action.startsWith("f3:")) {
            mc.field_71474_y.field_74330_P = Boolean.parseBoolean(action.substring(3));
        } else if (action.equals("xstate")) {
            SelfTest.report("crosshair: " + x.stateForTest());
        } else if (action.startsWith("xcolor:")) {
            x.colorForTest(Integer.parseInt(action.substring(7), 16));
        } else if (action.equals("xwarn")) {
            u.afterLoad(new JsonObject());
            SelfTest.report("crosshair load warning: " + u.getLoadWarning());
        } else if (action.equals("xlegacyimage")) {
            SelfTest.report("old image crosshairs: " + x.legacyImageForTest());
        } else if (action.equals("xkey")) {
            u.nextCrosshairProfile();
        } else if (action.startsWith("xslow:")) {
            x.morphSlowForTest(Float.parseFloat(action.substring(6)));
        } else if (action.startsWith("xwm:")) {
            FuriahsVisuals.instance.getWaterMark().setEnabled(Boolean.parseBoolean(action.substring(4)));
        } else if (action.startsWith("wmset:")) {
            String[] kv = action.substring(6).split("=", 2);
            boolean found = false;
            for (Setting s : FuriahsVisuals.instance.getWaterMark().getSettings()) {
                if (!s.getId().equals(kv[0])) continue;
                s.fromJson((JsonElement)(kv[1].equals("true") || kv[1].equals("false") ? new JsonPrimitive(Boolean.valueOf(Boolean.parseBoolean(kv[1]))) : (kv[1].matches("-?[0-9.]+") ? new JsonPrimitive((Number)Double.parseDouble(kv[1])) : new JsonPrimitive(kv[1]))));
                found = true;
            }
            if (!found) {
                SelfTest.report("no WaterMark setting " + kv[0]);
            }
        } else if (action.equals("xnotice")) {
            SelfTest.report("crosshair island notice: " + FuriahsVisuals.instance.getWaterMark().currentNoticeForTest());
        } else if (UiMoveHudTest.handles(action)) {
            UiMoveHudTest.run(mc, u, action);
        } else if (UiIntegrationTest.handles(action)) {
            UiIntegrationTest.run(mc, u, action);
        } else {
            return false;
        }
        return true;
    }

    private static UiModule ui() {
        return FuriahsVisuals.instance.getUi();
    }

    static int step(Minecraft mc) {
        String[][] script;
        UiModule u = UiSelfTest.ui();
        if (step == 0) {
            SelfTest.calm(mc);
            mc.field_71474_y.field_74319_N = false;
            u.setEnabled(true);
            SelfTest.aim(mc, 0.0f, 10.0f);
            step = 1;
            return 20;
        }
        int i = step - 1;
        String[][] stringArray = CROSSHAIR ? CROSSHAIR_SCRIPT : (SCOREBOARD ? SCOREBOARD_SCRIPT : (TAB ? TAB_SCRIPT : (CHAT ? CHAT_SCRIPT : (NAMETAG ? NAMETAG_SCRIPT : (ITEMHUD ? ITEMHUD_SCRIPT : (MOVEHUD ? MOVEHUD_SCRIPT : (script = INTEGRATION ? INTEGRATION_SCRIPT : SCRIPT)))))));
        if (i >= script.length) {
            HudGlint.progressOverride = Float.NaN;
            return -1;
        }
        String action = script[i][0];
        int wait = Integer.parseInt(script[i][1]);
        if (UiSelfTest.crosshair(mc, u, action)) {
            ++step;
            return wait;
        }
        if (action.equals("menu")) {
            mc.func_147108_a((GuiScreen)new FuriahScreen(null));
        } else if (action.equals("page")) {
            SelfTest.screen(mc).selectModuleForTest("ui");
        } else if (action.equals("close")) {
            mc.func_147108_a(null);
        } else if (action.equals("top")) {
            SelfTest.screen(mc).scrollToTopForTest();
        } else if (action.startsWith("scroll:")) {
            SelfTest.screen(mc).scrollForTest(Float.parseFloat(action.substring(7)));
        } else if (action.startsWith("reveal:")) {
            SelfTest.screen(mc).revealSettingForTest(action.substring(7));
        } else if (action.startsWith("tab:")) {
            u.selectForTest(action.substring(4));
        } else if (action.equals("apply")) {
            u.quickForTest(true);
        } else if (action.equals("vanilla")) {
            u.quickForTest(false);
        } else if (action.startsWith("set:")) {
            String[] kv = action.substring(4).split("=", 2);
            u.setForTest(kv[0], kv[1]);
        } else if (action.startsWith("theme:")) {
            FuriahsVisuals.instance.getTheme().set(Theme.Style.valueOf(action.substring(6)));
        } else if (action.startsWith("glint:")) {
            HudGlint.progressOverride = Float.parseFloat(action.substring(6));
        } else if (action.startsWith("search:")) {
            SelfTest.screen(mc).searchForTest(action.substring(7));
        } else if (action.startsWith("shot:")) {
            SelfTest.screenshot(mc, action.substring(5));
        } else if (action.startsWith("aim:")) {
            String[] a = action.substring(4).split(",");
            SelfTest.aim(mc, Float.parseFloat(a[0]), Float.parseFloat(a[1]));
        } else if (action.startsWith("time:")) {
            SelfTest.command(mc, "/time set " + action.substring(5));
        } else if (action.equals("report")) {
            SelfTest.report("ui: " + u.stateForTest());
        } else {
            throw new IllegalArgumentException("unknown ui self-test action " + action);
        }
        ++step;
        return wait;
    }
}

