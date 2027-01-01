from pathlib import Path
import re
vs=['1.21.4', '1.21.5', '1.21.6', '1.21.7', '1.21.8', '1.21.9', '1.21.10', '1.21.11', '26.1', '26.1.1', '26.1.2', '26.2', '26.3', '26.4', '26.4.1']
def gen(v,relay=False):
 i=vs.index(v)
 code=Path('src/Client.java.in').read_text(encoding='utf-8').replace('VERSION','v'+v.replace('.','_')).replace('@wayScreens@',Path('src/WayScreens.java.in').read_text(encoding='utf8'))
 code=code.replace('@playersView@',Path('src/PlayersView.java.in').read_text(encoding='utf8'))
 code=code.replace('@review@',Path('src/Review.java.in').read_text(encoding='utf8'))
 code=code.replace('@guideScreens@',Path('src/GuideScreens.java.in').read_text(encoding='utf8'))
 code=code.replace('@studio@',Path('src/Studio.java.in').read_text(encoding='utf8'))
 code=code.replace('@markers@',Path('src/Markers.java.in').read_text(encoding='utf8'))
 if relay:
  code=Path('src/Relay.java.in').read_text(encoding='utf8').replace('VERSION','v'+v.replace('.','_')).replace('@commonImports@','import net.minecraft.*;' if i<8 else 'import net.minecraft.resources.Identifier;')
 if i<5:
  events="""@Override public boolean method_25404(int key,int scan,int mods){
            if(listening>=0)return assign(key==256?null:class_3675.method_15985(key,scan));
            return super.method_25404(key,scan,mods);
        }
        @Override public boolean method_25402(double x,double y,int button){
            if(listening>=0)return assign(class_3675.class_307.field_1672.method_1447(button));
            return super.method_25402(x,y,button);
        }"""
 else:
  events="""@Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event){
            if(listening>=0)return assign(event.key()==256?null:InputApi.getKey(event));
            return super.keyPressed(event);
        }
        @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean twice){
            if(listening>=0)return assign(InputApi.Type.MOUSE.getOrCreate(event.button()));
            return super.mouseClicked(event,twice);
        }"""
  if i<8:
   events=events.replace('keyPressed','method_25404').replace('mouseClicked','method_25402').replace('net.minecraft.client.input.KeyEvent','class_11908').replace('net.minecraft.client.input.MouseButtonEvent','class_11909').replace('event.key()', 'event.comp_4795()').replace('InputApi.getKey','class_3675.method_15985').replace('InputApi.Type.MOUSE.getOrCreate(event.button())','class_3675.class_307.field_1672.method_1447(event.method_74245())')
 code=code.replace('@inputEvents@',events)
 if i<5:
  method,args,key,forward='method_25404','int key,int scan,int mods','key','key,scan,mods'
 elif i<8:
  method,args,key,forward='method_25404','class_11908 event','event.comp_4795()','event'
 else:
  method,args,key,forward='keyPressed','net.minecraft.client.input.KeyEvent event','event.key()','event'
 enter=f"""@Override public boolean {method}({args}){{
            if(({key}==257||{key}==335)&&submitField())return true;
            return super.{method}({forward});
        }}"""
 code=code.replace('@enterEvent@',enter)
 if i<8:
  for k,n in [('InputKey','class_3675.class_306'),('InputApi.UNKNOWN','class_3675.field_16237'),('InputApi.getKey','class_3675.method_15981'),('action.getName()', 'action.method_1431()'),('pending[i].getName()', 'pending[i].method_1441()'),('.options.save()', '.field_1690.method_1640()'),('.options.keyMappings','.field_1690.field_1839'),('clear.active','clear.field_22763')]:
   code=code.replace(k,n)
 else:
  code=code.replace('InputKey','InputApi.Key').replace('InputApi','com.mojang.blaze3d.platform.InputConstants')
 if i<8:
  attr=dict(imports='import net.minecraft.*;\nimport net.minecraft.class_9292.class_9293;\nimport net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;\nimport net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;',
   register='HudRenderCallback.EVENT.register((gui,delta)->render(gui));',
   key='KeyBindingHelper.registerKeyBinding(new class_304("key.wayfinder."+id,code,'+('"key.categories.misc"' if i<5 else 'class_304.class_11900.field_62556')+'))',
   screen='mc.field_1755',show='mc.method_1507',hidden='mc.field_1690.field_1842',camera='mc.field_1773.method_19418().method_19330()',
   face='class_7532.method_52722(g,(icon instanceof class_640 info?info.method_52810():((class_742)icon).method_52814()),x,y,size);',
   drawscreen='method_25394(Graphics gui,int mx,int my,float delta)',superdraw='super.method_25394(gui,mx,my,delta);')
  pipe='class_1921::method_62277' if i<2 else 'class_10799.field_56883'
  sprite='mc.method_58476().method_58516(new class_20(marker.comp_2405(),(byte)0,(byte)0,(byte)0,Optional.empty()))' if i<5 else 'g.method_72741(new class_4730(class_4722.field_61758,marker.comp_2405().comp_349().comp_2514()))'
  attr['sprite']='g.method_52709('+pipe+','+sprite+',x,y,size,size);'
  methods=dict(Minecraft='class_310',Screen='class_437',Button='class_4185',Tooltip='class_7919',KeyMapping='class_304',Graphics='class_332',Component='class_2561',ItemStack='class_1799',DataComponents='class_9334',Entry='class_9293',
      getInstance=1551,getName=5477,getTeam=5781,getTeamColor=22861,getX=23317,getY=23318,getZ=23321,isAlive=5805,isSpectator=7325,isInvisible=5767,isShiftKeyDown=5715,isAlliedTo=5722,getYRot=36454,players=18456,
      consumeClick=1436,getInventory=31548,getItem=5438,getMainHandItem=6047,getOffhandItem=6079,guiWidth=51421,guiHeight=51443,fill=25294,mapData=59529,getRegisteredName=55840,
      translatableWithFallback=48322,literal=43470,clearWidgets=37067,addRenderableWidget=37063,init=25426,onClose=25419,isPauseScreen=25421,builder=46430,bounds=46434,build=46431,setTooltip=47400)
  fields=dict(WIDTH=22789,HEIGHT=22790,MAP_ID=49646,MAP_DECORATIONS=49647)
  methods.update(isFocused=25370,mouseScrolled=25401,getUUID=5667,isDeadOrDying=29504,saveString=1428,getDisplayName=27445,getDefaultKey=1429,setKey=1422,resetMapping=1426,EditBox='class_342',setMaxLength=1880,setHint=47404,setValue=1852,getValue=1882,setInitialFocus=48265,
    getSingleplayerServer=1576,getCurrentServer=1558,getWorldPath=27050,getConnection=1562)
  attr.update(rootpath='class_5218.field_24188',address='remote.field_3761',remote='mc.method_1562().method_48296().method_10755()',dimension='mc.field_1687.method_27983().method_29177().toString()')
  code=code.replace('getInstance().player','getInstance().field_1724')
  code=code.replace('stack.get(','stack.method_57824(').replace('mc.font.width(','mc.font.method_1727(').replace('font.width(','font.method_1727(').replace('g.text(','g.method_51433(').replace('Tooltip.create(','Tooltip.method_47407(').replace('Component.translatableWithFallback("wayfinder.target.', 'class_2561.method_48321("wayfinder.target.')
  for k,n in [('mc.player',1724),('mc.level',1687),('mc.font',1772),('getInstance().font',1772),('state.scale',119),('tabButton.active',22763)]:
   code=code.replace(k,k.rsplit('.',1)[0]+'.field_'+str(n))
  for k,n in [('type',2405),('x',2406),('z',2407),('decorations',2404)]:code=code.replace('.'+k+'()','.comp_'+str(n)+'()')
  for obj in ['entry','old','target','player']:
   code=code.replace(obj+'.comp_2406()',obj+'.x()').replace(obj+'.comp_2407()',obj+'.z()')
  code=code.replace('g.method_51433(value,','g.text(value,')
  methods.update({k:'field_'+str(n) for k,n in fields.items()})
  for k,n in methods.items():
   code=re.sub(r'\b'+k+r'\b',('method_'+str(n) if isinstance(n,int) else n),code)
  if i>0:code=code.replace('method_57824','method_58694')
  # Keep UI labels, search terms and option keys independent of intermediary names.
  code=re.sub(r'"(?:[^"\\\n]|\\.)*"',lambda m:m.group().replace("method_18456","players"),code)
  code=code.replace('ref.method_1882()', 'ref.getValue()')
  code=code.replace('var p=e.method_1882()', 'var p=e.getValue()')
 else:
  attr=dict(imports='''import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.MapDecorations.Entry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;''',
      register='HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("trailstripe","compass"),'+('Client::render' if i>=13 else '(gui,delta)->render(gui)')+');',
      key='KeyMappingHelper.registerKeyMapping(new KeyMapping("key.wayfinder."+id,code,KeyMapping.Category.MISC))',
      screen='mc.screen' if i<11 else 'mc.gui.screen()',show='mc.setScreen' if i<11 else 'mc.gui.setScreen',
      hidden='mc.options.hideGui' if i<11 else 'mc.gui.hud.isHidden()',camera='mc.gameRenderer.'+('getMainCamera()' if i<11 else 'mainCamera()')+'.yRot()',
      face='PlayerFaceExtractor.extractRenderState(g,(icon instanceof net.minecraft.client.multiplayer.PlayerInfo info?info.getSkin():((AbstractClientPlayer)icon).getSkin()),x,y,size);',
      sprite='g.blitSprite('+('net.minecraft.client.gui.GuiPipeline.TEXTURED' if i>=13 else 'net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED')+',g.getSprite(new SpriteId(net.minecraft.client.renderer.Sheets.MAP_DECORATIONS_SHEET,marker.type().value().assetId())),x,y,size,size);',
      drawscreen='extractRenderState(GuiGraphicsExtractor gui'+('' if i>=13 else ',int mx,int my,float delta')+')',
      superdraw='super.extractRenderState(gui'+('' if i>=13 else ',mx,my,delta')+');')
  attr.update(rootpath='net.minecraft.world.level.storage.LevelResource.ROOT',address='remote.ip',remote='mc.getConnection().getConnection().getRemoteAddress()',dimension='mc.level.dimension().identifier().toString()')
  code=code.replace('Graphics gui','GuiGraphicsExtractor gui').replace('Graphics g,','GuiGraphicsExtractor g,').replace('this.WIDTH','this.width').replace('this.HEIGHT','this.height')
 if i<2:
  attr.update(push="var pose=gui.method_51448();pose.method_22903();",scale="pose.method_22905(scale,scale,1f);",pop="pose.method_22909();")
 else:
  attr.update(push="var pose=gui."+("method_51448()" if i<8 else "pose()")+";pose.pushMatrix();",scale="pose.scale(scale,scale);",pop="pose.popMatrix();")
 if i<8:
  attr.update(gold="value.method_25355(class_2561.method_43470(label).method_54663(0xffaa00));",subtitle="mc.field_1690.method_19345(0.8f)")
  code=code.replace("reset.active","reset.field_22763").replace("up.active","up.field_22763").replace("down.active","down.field_22763")
 else:
  attr.update(gold="value.setMessage(Component.literal(label).withColor(0xffaa00));",subtitle="mc.options.getBackgroundColor(0.8f)")
 if i<8:
  attr.update(currentBiome='mc.field_1687.method_23753(mc.field_1724.method_24515()).method_40230()',biomeId='key.method_29177().toString()',reach='mc.field_1690.method_42503().method_41753(),mc.field_1687.method_31605()',ray='me.method_5745(reach,1.0f,false)',blockHit='hit instanceof class_3965 blockHit && hit.method_17783()==class_239.class_240.field_1332',pos='blockHit.method_17777()',xyz='pos.method_10263(),pos.method_10264(),pos.method_10260()',copy='mc.field_1774.method_1455(text)',chat='new class_408(text'+(',false' if i>=5 else '')+')')
 else:
  attr.update(currentBiome='mc.level.getBiome(mc.player.blockPosition()).unwrapKey()',biomeId='key.identifier().toString()',reach='mc.options.renderDistance().get(),mc.level.getHeight()',ray='me.pick(reach,1.0f,false)',blockHit='hit instanceof net.minecraft.world.phys.BlockHitResult blockHit && hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK',pos='blockHit.getBlockPos()',xyz='pos.getX(),pos.getY(),pos.getZ()',copy='mc.keyboardHandler.setClipboard(text)',chat='new net.minecraft.client.gui.screens.ChatScreen(text,false)')
 if i<8:
  attr.update(event='END_WORLD_TICK',localDim='mc.field_1687.method_27983()',serverDim='world.method_27983()',worldServer='world.method_8503()',info='connection.method_2871(remote.id())')
 else:
  attr.update(event='END_LEVEL_TICK',localDim='mc.level.dimension()',serverDim='world.dimension()',worldServer='world.getServer()',info='connection.getPlayerInfo(remote.id())')
 if i<8:
  attr.update(manager='mc.method_1478()',resource='manager.method_14486(class_2960.method_60655("trailstripe",path))',stream='res.get().method_14482()',sound='me.method_5783(class_3417.field_14627,.6f,1.35f)',chatClass='class_408',containerClass='class_465',paste='mc.field_1774.method_1460()')
 else:
  attr.update(manager='mc.getResourceManager()',resource='manager.getResource(Identifier.fromNamespaceAndPath("trailstripe",path))',stream='res.get().open()',sound='me.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,.6f,1.35f)',chatClass='net.minecraft.client.gui.screens.ChatScreen',containerClass='net.minecraft.client.gui.screens.inventory.AbstractContainerScreen',paste='mc.keyboardHandler.getClipboard()')
 drag="""@Override public boolean mouseClicked(EVENT e,boolean twice){return (e.button()==0&&begin(e.x(),e.y()))||super.mouseClicked(e,twice);}
        @Override public boolean mouseDragged(EVENT e,double dx,double dy){return move(e.x(),e.y())||super.mouseDragged(e,dx,dy);}
        @Override public boolean mouseReleased(EVENT e){if(drag>=0){saveAdjustment();init();return true;}return super.mouseReleased(e);}"""
 if i<5:
  drag=drag.replace('EVENT e,boolean twice','EVENT e').replace('EVENT e','double mx,double my,int mb').replace('e,twice','mx,my,mb').replace('(e,dx','(mx,my,mb,dx').replace('(e);','(mx,my,mb);').replace('e.x()','mx').replace('e.y()','my').replace('e.button()','mb')
 if i<8:
  drag=drag.replace('init()','method_25426()').replace('mouseClicked','method_25402').replace('mouseDragged','method_25403').replace('mouseReleased','method_25406').replace('EVENT','class_11909').replace('e.x()','e.comp_4798()').replace('e.y()','e.comp_4799()').replace('e.button()','e.method_74245()')
 if i<8:
  attr.update(checkbox='class_4286.method_54787',checkPos='method_54789',checkSelected='method_54794',
              checkTip='method_54793',checkChange='method_54791',checkBuild='method_54788')
 else:
  attr.update(checkbox='net.minecraft.client.gui.components.Checkbox.builder',checkPos='pos',checkSelected='selected',
              checkTip='tooltip',checkChange='onValueChange',checkBuild='build')
 attr.update(dragEvents=drag.replace('EVENT','net.minecraft.client.input.MouseButtonEvent'))
 if i<8:
  attr.update(passUse='class_1269.field_5811',spawnKey='msg.method_10851() instanceof class_2588 tr&&tr.method_11022().equals("block.minecraft.set_spawn")',sleepPos='me.method_18398()')
  attr.update(look='mc.field_1765',feet='me.method_24515()',blockName='class_7923.field_41175.method_10221(mc.field_1687.method_8320(pos).method_26204()).toString()')
 else:
  attr.update(passUse='net.minecraft.world.InteractionResult.PASS',spawnKey='msg.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tr&&tr.getKey().equals("block.minecraft.set_spawn")',sleepPos='me.getSleepingPos()')
  attr.update(look='mc.hitResult',feet='me.blockPosition()',blockName='net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).toString()')
 if i<8:
  click='new class_2558(class_2558.class_2559.field_21462,text)' if i==0 else 'new class_2558.class_10606(text)'
  attr.update(linkEvent=click,styleClick='((class_2583)style).method_10970()',senderId='sender.getId()' if i<5 else 'sender.id()',chatLink='mc.field_1705.method_1743().method_1812(class_2561.method_43470(label).method_54663(0xffcc66).method_27694(style->style.method_10958(event)))',viewCam='mc.field_1773.method_19418()',eye='cam.'+('method_19326()' if i<7 else 'method_71156()'),viewArgs='eye.field_1352,eye.field_1351,eye.field_1350,cam.method_19330(),cam.method_19329(),mc.field_1690.method_41808().method_41753()')
 else:
  attr.update(linkEvent='new net.minecraft.network.chat.ClickEvent.CopyToClipboard(text)',styleClick='((net.minecraft.network.chat.Style)style).getClickEvent()',senderId='sender.id()',chatLink='mc.player.sendSystemMessage(Component.literal(label).withColor(0xffcc66).withStyle(style->style.withClickEvent(event)))',viewCam='mc.gameRenderer.'+('getMainCamera()' if i<11 else 'mainCamera()'),eye='cam.position()',viewArgs='eye.x,eye.y,eye.z,cam.yRot(),cam.xRot(),mc.options.fov().get()')
 # Non-loading chunk lookups on integrated and dedicated servers.
 attr['blockPos']='class_2338' if i<8 else 'net.minecraft.core.BlockPos'
 if i<8:
  attr.update(localWorld="server.method_3847(dim)",chunks="world.method_14178()",
    loaded="method_21730",refs="method_12179",startFor="method_12181",validStart="start.method_16657()",
    pieces="method_14963",pieceBox="method_14935",box="method_14969",inside="method_14662",center="method_22874",
    structureId="world.method_30349().method_30530(net.minecraft.class_7924.field_41246).method_10221(ref.getKey())")
 else:
  attr.update(localWorld="server.getLevel(dim)",chunks="world.getChunkSource()",
    loaded="getChunkNow",refs="getAllReferences",startFor="getStartForStructure",validStart="!start.getPieces().isEmpty()",
    pieces="getPieces",pieceBox="getBoundingBox",box="getBoundingBox",inside="isInside",center="getCenter",
    structureId="world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(ref.getKey())")
 if i<8:
  attr.update(payload='class_8710',channel='class_8710.class_9154',identifier='class_2960.method_60655',
   packetType='method_56479',codec='class_9139',c2s='playC2S',s2c='playS2C',serverWorld='class_3218',
   serverTicks='world.method_8503().method_3780()',serverDimension='world.method_27983().method_29177().toString()')
 else:
  payload='net.minecraft.network.protocol.common.custom.CustomPacketPayload'
  attr.update(payload=payload,channel=payload+'.Type',identifier='Identifier.fromNamespaceAndPath',
   packetType='type',codec='net.minecraft.network.codec.StreamCodec',c2s='serverboundPlay',s2c='clientboundPlay',
   serverWorld='net.minecraft.server.level.ServerLevel',serverTicks='world.getServer().getTickCount()',
   serverDimension='world.dimension().identifier().toString()')
 attr['listed']='connection.method_45732()' if i<8 else 'connection.getListedOnlinePlayers()'
 attr['profileName']='info.method_2966().getName()' if i<5 else 'info.method_2966().name()' if i<8 else 'info.getProfile().name()'
 attr['lootLabel']=attr['gold'].replace('0xffaa00','LOOTED_RGB').replace('(label)','("Looted")')
 attr['aimView']=attr['viewArgs'].rsplit(',',1)[0]
 attr['aimEntity']='mc.field_1765 instanceof class_3966 entityHit?entityHit.method_17782():null' if i<8 else 'mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult entityHit?entityHit.getEntity():null'
 attr['bindingName']='binding.method_1441()' if i<8 else 'binding.getName()'
 if i>=12:
  # SDL changed the keyboard codes, including the unbound key.
  for old,new in [('74','KEY_J'),('89','KEY_Y'),('78','KEY_N'),('-1','UNKNOWN.getValue()')]:
   code=re.sub(r'(=key\("[a-z]+",)'+old+r'\);',r'\1com.mojang.blaze3d.platform.InputConstants.'+new+');',code)
  code=code.replace('event.key()==256','event.key()==41').replace('event.key()==257||event.key()==335','event.key()==40||event.key()==88')
 for k,n in attr.items():code=code.replace('@'+k+'@',n.replace('Graphics gui','class_332 gui'))
 return code
