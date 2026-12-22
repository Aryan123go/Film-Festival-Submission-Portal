# Request checklist. Start the app first, then run this in a second window.
$base = "http://localhost:8080/api"
$run = Get-Date -Format "HHmmss"

function Check($name, $expected, $method, $path, $body, $pattern) {
    $a = @{ Method = $method; Uri = "$base$path"; UseBasicParsing = $true }
    if ($body) { $a.Body = $body; $a.ContentType = "application/json" }
    try { $r = Invoke-WebRequest @a; $code = [int]$r.StatusCode; $text = $r.Content }
    catch { $code = [int]$_.Exception.Response.StatusCode; $text = "" }
    $ok = ($code -eq $expected) -and (-not $pattern -or $text -match $pattern)
    $label = if ($ok) { "PASS" } else { "FAIL" }
    Write-Host "$label  $name ($method $path -> $code, expected $expected)"
    $script:results += "$label  $name ($method $path -> $code, expected $expected)"
    $script:last = $text
}
$script:results = @()

$mira = "{`"name`":`"Mira Sen`",`"email`":`"mira$run@example.test`",`"bio`":`"Independent documentary filmmaker`",`"tags`":[`"documentary`"]}"
Check "create profile" 201 POST "/profiles" $mira
$p = ($script:last | ConvertFrom-Json).id
Check "duplicate email" 409 POST "/profiles" $mira
Check "invalid profile" 400 POST "/profiles" '{"name":""}'
Check "list profiles" 200 GET "/profiles" $null "Mira Sen"
Check "get profile" 200 GET "/profiles/$p" $null "Mira Sen"
Check "replace profile" 200 PUT "/profiles/$p" $mira
Check "patch profile keeps name" 200 PATCH "/profiles/$p" '{"bio":"Updated bio"}' "Mira Sen"
Check "mixed-case profile search" 200 GET "/profiles/search?tag=DocuMentary" $null "Mira Sen"
Check "missing profile" 404 GET "/profiles/999999"

$film = "{`"title`":`"Night Market`",`"synopsis`":`"Short documentary about an evening market`",`"tags`":[`"short-film`"],`"filmmakerId`":$p}"
Check "create listing" 201 POST "/listings" $film
$f = ($script:last | ConvertFrom-Json).id
Check "unknown owner on create" 404 POST "/listings" ($film -replace "`"filmmakerId`":$p", "`"filmmakerId`":999999")
Check "invalid listing" 400 POST "/listings" '{"title":""}'
Check "list listings" 200 GET "/listings" $null "Night Market"
Check "get listing" 200 GET "/listings/$f" $null "Night Market"
Check "replace listing" 200 PUT "/listings/$f" $film
Check "patch listing keeps title" 200 PATCH "/listings/$f" '{"synopsis":"Updated","title":null}' "Night Market"
Check "mixed-case listing search" 200 GET "/listings/search?tag=SHORT-Film" $null "Night Market"
Check "no results" 200 GET "/listings/search?tag=none$run" $null "^\[\]$"
Check "listings by owner" 200 GET "/listings/by-owner/$p" $null "Night Market"
Check "unknown owner" 404 GET "/listings/by-owner/999999"
Check "missing listing" 404 GET "/listings/999999"

$script:results | Out-File -Encoding utf8 verification.txt
