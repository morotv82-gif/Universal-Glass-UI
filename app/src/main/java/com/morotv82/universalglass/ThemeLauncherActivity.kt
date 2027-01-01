package com.morotv82.universalglass
import android.content.Intent
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ThemeLauncherActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge()
  setContent{LauncherHome()}
 }
}
@Composable private fun LauncherHome(){
 val context=LocalContext.current
 val widgetHost=remember{AppWidgetHost(context,2048)}
 val widgetManager=remember{AppWidgetManager.getInstance(context)}
 val prefs=remember{context.getSharedPreferences(ThemeCatalog.PREFS,android.content.Context.MODE_PRIVATE)}
 var themeId by remember{mutableStateOf(prefs.getString(ThemeCatalog.KEY_ACTIVE_THEME,"ios"))}
 var searchQuery by remember{mutableStateOf("")}
 var dockPackages by remember{mutableStateOf(prefs.getString("launcher_dock_packages","").orEmpty().split(",").filter{it.isNotBlank()})}
 var widgetIds by remember{mutableStateOf(prefs.getString("launcher_widget_ids","").orEmpty().split(",").mapNotNull{it.toIntOrNull()})}
 val widgetPicker=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){result->
  val id=result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1)?:-1
  if(result.resultCode==android.app.Activity.RESULT_OK && id>=0){widgetIds=(widgetIds+id).distinct();prefs.edit().putString("launcher_widget_ids",widgetIds.joinToString(",")).apply()}
  else if(id>=0)widgetHost.deleteAppWidgetId(id)
 }
 DisposableEffect(widgetHost){runCatching{widgetHost.startListening()};onDispose{runCatching{widgetHost.stopListening()}}}
 var activeIconPack by remember{mutableStateOf(prefs.getString("active_icon_pack",null))}\n val studioLauncher=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){themeId=prefs.getString(ThemeCatalog.KEY_ACTIVE_THEME,"ios");activeIconPack=prefs.getString("active_icon_pack",null)}
 val openStudio={studioLauncher.launch(Intent(context,ThemeStudioActivity::class.java))}
 val theme=ThemeCatalog.get(themeId)\n val activeIconPack=prefs.getString("active_icon_pack",null)
 val apps=remember{
  val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
  val results: List<ResolveInfo> =if(android.os.Build.VERSION.SDK_INT>=33)
   context.packageManager.queryIntentActivities(intent,PackageManager.ResolveInfoFlags.of(0))
  else {
   @Suppress("DEPRECATION")
   context.packageManager.queryIntentActivities(intent,0)
  }
  results.sortedBy{it.loadLabel(context.packageManager).toString().lowercase()}
 }
 val filteredApps=remember(apps,searchQuery){apps.filter{it.loadLabel(context.packageManager).toString().contains(searchQuery.trim(),ignoreCase=true)}}
 MaterialTheme(colorScheme=darkColorScheme(background=theme.background,surface=theme.surface,primary=theme.accent,onBackground=Color.White,onSurface=Color.White)){
  Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(theme.background,theme.surface.copy(alpha=0.95f)))).padding(horizontal=16.dp,vertical=12.dp)){
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){
     Text(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),color=Color.White,fontSize=38.sp,fontWeight=FontWeight.Light)
     Text(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM")),color=Color.White.copy(alpha=0.72f),fontSize=12.sp)
    }
    Column(horizontalAlignment=Alignment.End){TextButton(onClick={val id=widgetHost.allocateAppWidgetId();widgetPicker.launch(Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id))}){Text("+ ويدجت",color=theme.accent)};TextButton(onClick=openStudio){Text("الثيمات",color=theme.accent)}}
   }
   Spacer(Modifier.height(12.dp))
   if(widgetIds.isNotEmpty()){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
     widgetIds.forEach{widgetId->
      val info=remember(widgetId){widgetManager.getAppWidgetInfo(widgetId)}
      if(info!=null)Box(Modifier.weight(1f).height(150.dp).clip(RoundedCornerShape(20.dp)).background(theme.surface.copy(alpha=0.75f))){
       AndroidView(factory={widgetHost.createView(context,widgetId,info).apply{setAppWidget(widgetId,info)}},modifier=Modifier.fillMaxSize())
      }
     }
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){TextButton(onClick={widgetIds.lastOrNull()?.let{widgetHost.deleteAppWidgetId(it);widgetIds=widgetIds.dropLast(1);prefs.edit().putString("launcher_widget_ids",widgetIds.joinToString(",")).apply()}}){Text("إزالة آخر ويدجت",color=theme.accent)}}
   }
   Spacer(Modifier.height(8.dp))
   Text("تطبيقاتك",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
   Spacer(Modifier.height(8.dp))
   OutlinedTextField(value=searchQuery,onValueChange={searchQuery=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("ابحث عن تطبيق",color=Color.White.copy(alpha=0.55f))},textStyle=androidx.compose.ui.text.TextStyle(color=Color.White,fontSize=14.sp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=theme.accent,unfocusedBorderColor=theme.surface,focusedTextColor=Color.White,unfocusedTextColor=Color.White))
   Spacer(Modifier.height(10.dp))
   LazyVerticalGrid(columns=GridCells.Fixed(theme.columns),modifier=Modifier.weight(1f),contentPadding=PaddingValues(bottom=16.dp),
    verticalArrangement=Arrangement.spacedBy(18.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
    items(filteredApps,key={it.activityInfo.packageName+"/"+it.activityInfo.name}){app->LauncherAppItem(app,theme,activeIconPack,dockPackages.contains(app.activityInfo.packageName),{pkg->dockPackages=if(dockPackages.contains(pkg))dockPackages-pkg else (dockPackages+pkg).distinct().take(5);prefs.edit().putString("launcher_dock_packages",dockPackages.joinToString(",")).apply()})}
   }
   if(dockPackages.isNotEmpty())Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(theme.surface.copy(alpha=0.88f)).padding(horizontal=8.dp,vertical=8.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
    dockPackages.forEach{pkg->val app=apps.firstOrNull{it.activityInfo.packageName==pkg};if(app!=null)TextButton(onClick={context.packageManager.getLaunchIntentForPackage(pkg)?.let{runCatching{context.startActivity(it)}}}){Text(app.loadLabel(context.packageManager).toString().take(9),color=theme.accent,maxLines=1)}}
   }
   Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(theme.surface.copy(alpha=0.88f)).padding(horizontal=18.dp,vertical=8.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){
    Text("⌕",color=theme.accent,fontSize=24.sp)
    Text(if(searchQuery.isBlank())"كل التطبيقات: ${apps.size}" else "النتائج: ${filteredApps.size}",color=Color.White.copy(alpha=0.8f),fontSize=13.sp)
    TextButton(onClick=openStudio){Text("تخصيص",color=theme.accent)}
   }
  }
 }
}
@Composable private fun LauncherAppItem(app:ResolveInfo,theme:DeviceTheme,iconPack:String?,pinned:Boolean,onPin:(String)->Unit){
 val context=LocalContext.current
 val icon=remember(app.activityInfo.packageName,app.activityInfo.name,iconPack){
  runCatching{
   val drawable=IconPackRepository.iconFor(context,iconPack,app.activityInfo.packageName,app.activityInfo.name)?:app.loadIcon(context.packageManager)
   val width=drawable.intrinsicWidth.coerceIn(1,192)
   val height=drawable.intrinsicHeight.coerceIn(1,192)
   Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888).also{bitmap->
    val canvas=Canvas(bitmap);drawable.setBounds(0,0,width,height);drawable.draw(canvas)
   }
  }.getOrNull()
 }
 val label=remember(app){app.loadLabel(context.packageManager).toString()}
 Column(Modifier.fillMaxWidth().clickable{
  val launch=context.packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)
  if(launch!=null)runCatching{context.startActivity(launch)}
 },horizontalAlignment=Alignment.CenterHorizontally){
  Box(Modifier.size(58.dp).clip(RoundedCornerShape(theme.iconShape.dp)).background(theme.surface.copy(alpha=0.8f)),contentAlignment=Alignment.Center){
   if(icon!=null)Image(icon.asImageBitmap(),contentDescription=label,modifier=Modifier.fillMaxSize().padding(7.dp))
  }
  Spacer(Modifier.height(5.dp))
  Text(label,color=Color.White,fontSize=10.sp,maxLines=1,textAlign=TextAlign.Center)
  TextButton(onClick={onPin(app.activityInfo.packageName)},contentPadding=PaddingValues(horizontal=4.dp,vertical=0.dp)){Text(if(pinned)"مثبّت ✓" else "+ تثبيت",color=theme.accent,fontSize=9.sp)}
 }
}
