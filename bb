-- DRAGON X V3 | Roblox Studio demo (LocalScript in StarterPlayerScripts)
-- Local simulation only. Does not connect to third-party game systems.
local Players = game:GetService('Players')
local UIS = game:GetService('UserInputService')
local player = Players.LocalPlayer
local pg = player:WaitForChild('PlayerGui')
local old = pg:FindFirstChild('DragonXDemo')
if old then old:Destroy() end
local gui = Instance.new('ScreenGui')
gui.Name = 'DragonXDemo'; gui.ResetOnSpawn = false; gui.Parent = pg
local red = Color3.fromRGB(235,48,68)
local function make(class,parent,props)
 local o=Instance.new(class)
 for k,v in pairs(props) do o[k]=v end
 o.Parent=parent; return o
end
local function rounded(o) make('UICorner',o,{CornerRadius=UDim.new(0,8)}) end
local main=make('Frame',gui,{Size=UDim2.fromOffset(430,470),Position=UDim2.new(.5,-215,.5,-235),BackgroundColor3=Color3.fromRGB(15,15,20),BorderSizePixel=0})
rounded(main)
make('UIScale',main,{Scale=math.min(1,workspace.CurrentCamera.ViewportSize.X/450,workspace.CurrentCamera.ViewportSize.Y/490)})
local function label(parent,txt,x,y,w,h,color,size)
 return make('TextLabel',parent,{Text=txt,Position=UDim2.fromOffset(x,y),Size=UDim2.fromOffset(w,h),BackgroundTransparency=1,TextColor3=color,TextSize=size,Font=Enum.Font.GothamBold,TextXAlignment=Enum.TextXAlignment.Left})
end
label(main,'DRAGON X / ULTIMATE HUB V3',14,8,400,30,red,20)
label(main,'STUDIO DEMO  |  G = OPEN / CLOSE',14,39,400,20,Color3.fromRGB(170,170,180),12)
local stats=label(main,'',14,61,400,42,Color3.fromRGB(235,235,240),13)
stats.TextWrapped=true
local enabled={}; local buttons={}
local names={'AUTO COLLECT EGGS','AUTO HATCH','AUTO FEED','AUTO PLACE','AUTO FARM','AUTO REBIRTH','TELEPORT','VISUALS'}
local data={eggs=0,dragons=0,food=0,coins=0,rebirths=0,level=0,placed=0}
local function refresh()
 stats.Text=string.format('Eggs: %d | Dragons: %d | Food: %d | Coins: %d\nLevel: %d | Placed: %d | Rebirths: %d',data.eggs,data.dragons,data.food,data.coins,data.level,data.placed,data.rebirths)
end
local status=label(main,'Simulation ready',14,420,400,25,Color3.fromRGB(180,180,190),12)
local function paint(i)
 buttons[i].Text=names[i]..(enabled[i] and '   ON' or '   OFF')
 buttons[i].BackgroundColor3=enabled[i] and Color3.fromRGB(135,29,43) or Color3.fromRGB(32,32,40)
end
for i,name in ipairs(names) do
 local b=make('TextButton',main,{Position=UDim2.fromOffset(14+((i-1)%2)*204,112+math.floor((i-1)/2)*57),Size=UDim2.fromOffset(194,48),Text=name,TextSize=12,Font=Enum.Font.GothamBold,TextColor3=Color3.new(1,1,1),BorderSizePixel=0})
 rounded(b); buttons[i]=b; paint(i)
 b.Activated:Connect(function() enabled[i]=not enabled[i]; paint(i); status.Text=name..(enabled[i] and ' enabled' or ' disabled') end)
end
local stop=make('TextButton',main,{Position=UDim2.fromOffset(14,355),Size=UDim2.fromOffset(398,48),Text='STOP ALL',Font=Enum.Font.GothamBold,TextSize=15,TextColor3=Color3.new(1,1,1),BackgroundColor3=red,BorderSizePixel=0})
rounded(stop)
stop.Activated:Connect(function() for i=1,#names do enabled[i]=false; paint(i) end; status.Text='All functions stopped' end)
local toggle=make('TextButton',gui,{Position=UDim2.fromOffset(8,100),Size=UDim2.fromOffset(70,32),Text='DRAGON X',Font=Enum.Font.GothamBold,TextSize=10,TextColor3=Color3.new(1,1,1),BackgroundColor3=red})
rounded(toggle)
toggle.Activated:Connect(function() main.Visible=not main.Visible end)
local input=UIS.InputBegan:Connect(function(key,processed) if not processed and key.KeyCode==Enum.KeyCode.G then main.Visible=not main.Visible end end)
gui.Destroying:Connect(function() input:Disconnect() end)
refresh()
while gui.Parent do
 task.wait(1)
 if not gui.Parent then break end
 if enabled[1] then data.eggs+=1 end
 if enabled[2] and data.eggs>0 then data.eggs-=1; data.dragons+=1 end
 if enabled[5] then data.coins+=25*(1+data.rebirths); data.food+=2 end
 if enabled[3] and data.food>0 and data.dragons>0 then data.food-=1; data.level+=1 end
 if enabled[4] and data.placed<data.dragons then data.placed+=1 end
 if enabled[6] and data.coins>=1000 then data.coins-=1000; data.rebirths+=1; data.level=0 end
 if enabled[7] then status.Text='Teleport: demo only; no destination configured' end
 if enabled[8] then stats.TextColor3=red else stats.TextColor3=Color3.fromRGB(235,235,240) end
 refresh()
end
