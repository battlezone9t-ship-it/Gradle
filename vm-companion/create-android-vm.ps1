param(
 [Parameter(Mandatory=$true)][string]$IsoPath,
 [string]$VmName="BLACKBOX-NEXT-Android",
 [int]$MemoryMB=4096,[int]$CpuCount=2,[int]$DiskSizeMB=32768
)
$ErrorActionPreference="Stop"
if(-not(Test-Path $IsoPath)){throw "ISO not found: $IsoPath"}
if(-not(Get-Command VBoxManage -ErrorAction SilentlyContinue)){throw "Install Oracle VirtualBox and add VBoxManage to PATH."}
$folder=Join-Path $env:USERPROFILE "VirtualBox VMs\$VmName"
New-Item -ItemType Directory -Force -Path $folder | Out-Null
$disk=Join-Path $folder "$VmName.vdi"
& VBoxManage createvm --name $VmName --ostype Linux_64 --register
& VBoxManage modifyvm $VmName --memory $MemoryMB --cpus $CpuCount --vram 128 --graphicscontroller vmsvga --boot1 dvd --nic1 nat
& VBoxManage createmedium disk --filename $disk --size $DiskSizeMB --format VDI
& VBoxManage storagectl $VmName --name SATA --add sata --controller IntelAhci
& VBoxManage storageattach $VmName --storagectl SATA --port 0 --device 0 --type hdd --medium $disk
& VBoxManage storagectl $VmName --name IDE --add ide
& VBoxManage storageattach $VmName --storagectl IDE --port 0 --device 0 --type dvddrive --medium $IsoPath
Write-Host "VM created. Start it in VirtualBox and install Android-x86."
