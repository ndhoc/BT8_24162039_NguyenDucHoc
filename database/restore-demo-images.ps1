
param(
    [string]$Destination = (Join-Path $PSScriptRoot '../uploads/products')
)

$ErrorActionPreference = 'Stop'
$source = Join-Path $PSScriptRoot '../src/main/resources/demo-images'
$images = @{
      1 = 'phone.png'
      2 = 'tablet.png'
      3 = 'speaker.png'
      4 = 'camera.png'
      5 = 'laptop.png'
      6 = 'mouse.png'
      7 = 'keyboard.png'
      8 = 'monitor.png'
      9 = 'headphones.png'
     10 = 'ssd.png'
     11 = 'webcam.png'
     12 = 'stand.png'
     13 = 'laptop-side.png'
     14 = 'keyboard-top.png'
     15 = 'phone-back.png'
    101 = 'laptop.png'
    102 = 'phone.png'
    103 = 'keyboard.png'
    104 = 'headphones.png'
    105 = 'ssd.png'
}

[System.IO.Directory]::CreateDirectory($Destination) | Out-Null
foreach ($image in $images.GetEnumerator()) {
    $name = '26f83513-63b1-4485-8f00-{0:D12}.png' -f $image.Key
    $target = Join-Path $Destination $name
    if (-not (Test-Path -LiteralPath $target)) {
        Copy-Item -LiteralPath (Join-Path $source $image.Value) -Destination $target
    }
}
