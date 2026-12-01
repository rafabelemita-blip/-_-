-- DRAGON X V4 | standalone Roblox Studio test world, LocalScript
-- Put in StarterPlayer > StarterPlayerScripts; use Play. No third-party game integration.
local Players=game:GetService('Players')
local UIS=game:GetService('UserInputService')
local Run=game:GetService('RunService')
if not Run:IsStudio() then warn('Dragon X V4: Studio test edition only'); return end
local p=Players.LocalPlayer
local pg=p:WaitForChild('PlayerGui')
local old=pg:FindFirstChild('DragonXDemoV4'); if old then old:Destroy() end
local oldWorld=workspace:FindFirstChild('DragonXLocalTest'); if oldWorld then oldWorld:Destroy() end
local C={bg=Color3.fromRGB(13,15,22),side=Color3.fromRGB(20,23,33),panel=Color3.fromRGB(27,31,43),line=Color3.fromRGB(46,51,67),red=Color3.fromRGB(244,64,88),white=Color3.fromRGB(239,242,250),muted=Color3.fromRGB(151,161,182),green=Color3.fromRGB(68,221,157)}
local function new(kind,parent,props)
 local o=Instance.new(kind); for k,v in pairs(props or {}) do o[k]=v end; o.Parent=parent; return o
end
local function round(o,n) new('UICorner',o,{CornerRadius=UDim.new(0,n or 10)}) end
local function text(parent,s,x,y,w,h,size,color,bold)
 return new('TextLabel',parent,{Position=UDim2.fromOffset(x,y),Size=UDim2.fromOffset(w,h),BackgroundTransparency=1,Text=s,TextColor3=color or C.white,Font=bold and Enum.Font.GothamBold or Enum.Font.Gotham,TextSize=size or 14,TextXAlignment=Enum.TextXAlignment.Left})
end
local function button(parent,s,x,y,w,h,color)
 local b=new('TextButton',parent,{Position=UDim2.fromOffset(x,y),Size=UDim2.fromOffset(w,h),BackgroundColor3=color or C.panel,BorderSizePixel=0,Text=s,TextColor3=C.white,Font=Enum.Font.GothamBold,TextSize=13,AutoButtonColor=true}); round(b); return b
end
local gui=new('ScreenGui',pg,{Name='DragonXDemoV4',ResetOnSpawn=false,ZIndexBehavior=Enum.ZIndexBehavior.Sibling})
local root=new('Frame',gui,{AnchorPoint=Vector2.new(.5,.5),Position=UDim2.fromScale(.5,.5),Size=UDim2.fromOffset(690,460),BackgroundColor3=C.bg,BorderSizePixel=0}); round(root,16); new('UIStroke',root,{Color=C.line,Thickness=1})
local scale=new('UIScale',root,{Scale=1})
local function resize() local cam=workspace.CurrentCamera; if cam then local v=cam.ViewportSize; scale.Scale=math.min(1,(v.X-20)/690,(v.Y-35)/460) end end
resize(); local resizeConn; if workspace.CurrentCamera then resizeConn=workspace.CurrentCamera:GetPropertyChangedSignal('ViewportSize'):Connect(resize) end
local side=new('Frame',root,{Size=UDim2.fromOffset(180,460),BackgroundColor3=C.side,BorderSizePixel=0}); round(side,16)
text(side,'DRAGON X',18,15,160,29,23,C.red,true)
text(side,'V4  /  TEST EDITION',18,46,160,20,11,C.muted,true)
local page=new('Frame',root,{Position=UDim2.fromOffset(196,16),Size=UDim2.fromOffset(478,428),BackgroundTransparency=1})
local heading=text(page,'',0,0,410,32,25,C.white,true)
local subtitle=text(page,'',0,35,460,20,12,C.muted)
local close=button(page,'×',442,0,35,32); close.Activated:Connect(function() root.Visible=false end)
local open=button(gui,'DRAGON X',12,75,105,34,C.red); open.Activated:Connect(function() root.Visible=not root.Visible end)
local input=UIS.InputBegan:Connect(function(k,used) if not used and k.KeyCode==Enum.KeyCode.G then root.Visible=not root.Visible end end)
local status=text(page,'Ready',0,398,478,25,12,C.muted)
local body=new('Frame',page,{Position=UDim2.fromOffset(0,66),Size=UDim2.fromOffset(478,320),BackgroundTransparency=1})
local world=new('Folder',workspace,{Name='DragonXLocalTest'})
local char=p.Character or p.CharacterAdded:Wait(); local hrp=char:WaitForChild('HumanoidRootPart')
local origin=hrp.Position+Vector3.new(0,0,65)
local function part(name,pos,size,color,shape)
 local o=new('Part',world,{Name=name,Position=pos,Size=size,Color=color,Anchored=true,CanCollide=false,Material=Enum.Material.SmoothPlastic}); if shape then o.Shape=shape end; return o
end
local zones={Eggs=origin, Farm=origin+Vector3.new(45,0,0), Habitat=origin+Vector3.new(-45,0,0)}
for name,pos in pairs(zones) do local pad=part(name..' Zone',pos-Vector3.new(0,3.5,0),Vector3.new(32,1,32),C.panel); pad.CanCollide=true; local b=new('BillboardGui',pad,{Size=UDim2.fromOffset(150,36),StudsOffset=Vector3.new(0,4,0),AlwaysOnTop=true}); text(b,name,0,0,150,36,19,C.white,true).TextXAlignment=Enum.TextXAlignment.Center end
local eggColors={Color3.fromRGB(115,210,157),Color3.fromRGB(87,159,255),Color3.fromRGB(230,107,255),Color3.fromRGB(255,189,62)}
local rarities={'Common','Rare','Epic','Legendary'}
local eggs={}; local drops={}; local inventory={}; local dragons={}; local placed={}; local coins,food,rebirths=0,0,0
local enabled={}; local highlights={}; local previous; local statsLabels={}; local nav={}; local current='Overview'; local running=true; local rng=Random.new()
local function rarity() local n=rng:NextInteger(1,100); return n<=60 and 1 or n<=85 and 2 or n<=97 and 3 or 4 end
local function spawnEgg() local r=rarity(); local o=part(rarities[r]..' Egg',zones.Eggs+Vector3.new(rng:NextNumber(-12,12),-1,rng:NextNumber(-12,12)),Vector3.new(1.7,2.4,1.7),eggColors[r],Enum.PartType.Ball); eggs[o]=r end
local function spawnDrop() local o=part('Farm crystal',zones.Farm+Vector3.new(rng:NextNumber(-12,12),-1,rng:NextNumber(-12,12)),Vector3.new(1.2,1.8,1.2),C.green); o.Material=Enum.Material.Neon; drops[o]=true end
for i=1,12 do spawnEgg(); spawnDrop() end
local function collectEgg() local o,r=next(eggs); if not o then return end; eggs[o]=nil; o:Destroy(); table.insert(inventory,r); spawnEgg() end
local function hatch() if #inventory==0 then return end; local r=table.remove(inventory,1); table.insert(dragons,{rarity=r,level=1}); end
local function feed() if food<1 or #dragons==0 then return end; local best=dragons[1]; for _,d in ipairs(dragons) do if d.rarity>best.rarity then best=d end end; if best.level>=100 then return end; food-=1; best.level+=1 end
local function placeDragon() if #placed>=12 then return end; for i,d in ipairs(dragons) do if not d.model then local n=#placed; local o=part(rarities[d.rarity]..' Dragon',zones.Habitat+Vector3.new(-10+(n%4)*6,0,-8+math.floor(n/4)*7),Vector3.new(3,2,4),eggColors[d.rarity],Enum.PartType.Ball); d.model=o; table.insert(placed,o); return end end end
local function farm() local o=next(drops); if not o then return end; drops[o]=nil; o:Destroy(); coins+=25*(1+rebirths); food+=3; spawnDrop() end
local function rebirth() if coins<1000 then return end; coins-=1000; rebirths+=1; for _,d in ipairs(dragons) do d.level=1 end end
local function teleport(name) local c=p.Character; if not c then return end; previous=c:GetPivot(); c:PivotTo(CFrame.new(zones[name]+Vector3.new(0,3,0))); status.Text='Test destination: '..name end
local function refreshVisuals() for o,h in pairs(highlights) do if not o.Parent or not enabled.Visuals then h:Destroy(); highlights[o]=nil end end; if enabled.Visuals then for o in pairs(eggs) do if not highlights[o] then highlights[o]=new('Highlight',o,{FillColor=o.Color,OutlineColor=C.white,FillTransparency=.55,DepthMode=Enum.HighlightDepthMode.AlwaysOnTop}) end end end end
local actions={Collect=collectEgg,Hatch=hatch,Feed=feed,Place=placeDragon,Farm=farm,Rebirth=rebirth}
local descriptions={Overview='Live progress in the local test world.',Eggs='Collect test eggs and hatch new companions.',Dragons='Feed and position your test dragons.',Progress='Gather crystals and unlock rebirths.',Teleport='Travel between the three local test zones.',Visuals='Highlight eggs inside this test world.'}
local function updateStats() local best=0; for _,d in ipairs(dragons) do best=math.max(best,d.level) end; local v={#inventory,#dragons,coins,food,rebirths,best,#placed}; for i,l in pairs(statsLabels) do l.Text=tostring(v[i]) end end
local function card(y,title,desc,key)
 local f=new('Frame',body,{Position=UDim2.fromOffset(0,y),Size=UDim2.fromOffset(478,80),BackgroundColor3=C.panel,BorderSizePixel=0}); round(f,12)
 text(f,title,14,9,350,23,15,C.white,true); text(f,desc,14,38,355,25,11,C.muted)
 local b=button(f,'',374,20,90,39); local function paint() b.Text=enabled[key] and 'ON  ●' or 'OFF  ○'; b.BackgroundColor3=enabled[key] and Color3.fromRGB(25,112,83) or C.line end; paint()
 b.Activated:Connect(function() enabled[key]=not enabled[key]; paint(); status.Text=title..(enabled[key] and ' enabled' or ' disabled'); if key=='Visuals' then refreshVisuals() end end)
end
local function render(name)
 current=name; heading.Text=name; subtitle.Text=descriptions[name]; statsLabels={}; body:ClearAllChildren()
 for n,b in pairs(nav) do b.BackgroundColor3=n==name and Color3.fromRGB(93,35,49) or C.side end
 if name=='Overview' then
  local labels={'Eggs','Dragons','Coins','Food','Rebirths','Best level','Placed'}
  for i,s in ipairs(labels) do local x=((i-1)%3)*161; local y=math.floor((i-1)/3)*95; local f=new('Frame',body,{Position=UDim2.fromOffset(x,y),Size=UDim2.fromOffset(151,84),BackgroundColor3=C.panel,BorderSizePixel=0}); round(f); text(f,s,12,8,130,20,12,C.muted); statsLabels[i]=text(f,'0',12,31,130,39,25,C.white,true) end; updateStats()
 elseif name=='Eggs' then card(0,'Auto Collect Eggs','Pick up eggs generated in the test zone.','Collect'); card(90,'Auto Hatch','Convert collected eggs into dragons.','Hatch')
 elseif name=='Dragons' then card(0,'Auto Feed','Level up your highest-rarity dragon.','Feed'); card(90,'Auto Place','Place up to 12 dragons in the habitat.','Place')
 elseif name=='Progress' then card(0,'Auto Farm','Collect crystals for coins and food.','Farm'); card(90,'Auto Rebirth','Rebirth when you reach 1,000 coins.','Rebirth')
 elseif name=='Teleport' then for i,n in ipairs({'Eggs','Farm','Habitat'}) do local b=button(body,'Go to '..n,0,(i-1)*63,478,52); b.Activated:Connect(function() teleport(n) end) end; local back=button(body,'Return to previous position',0,189,478,52); back.Activated:Connect(function() if previous and p.Character then p.Character:PivotTo(previous); previous=nil; status.Text='Returned' end end)
 elseif name=='Visuals' then card(0,'Egg Highlights','Display outlines on generated test eggs.','Visuals') end
end
for i,n in ipairs({'Overview','Eggs','Dragons','Progress','Teleport','Visuals'}) do local b=button(side,n,12,82+(i-1)*44,156,38,C.side); nav[n]=b; b.Activated:Connect(function() render(n) end) end
local stop=button(side,'STOP ALL',12,366,156,44,C.red); stop.Activated:Connect(function() table.clear(enabled); refreshVisuals(); render(current); status.Text='All automation stopped' end)
text(side,'LOCAL SANDBOX',17,425,150,20,11,C.muted,true)
render('Overview')
local conn=gui.Destroying:Connect(function() running=false; input:Disconnect(); if resizeConn then resizeConn:Disconnect() end; if world.Parent then world:Destroy() end end)
while running and gui.Parent do task.wait(.75); if not running then break end; for _,key in ipairs({'Collect','Hatch','Farm','Feed','Place','Rebirth'}) do if enabled[key] then actions[key]() end end; refreshVisuals(); updateStats() end
