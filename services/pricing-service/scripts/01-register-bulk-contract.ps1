$ErrorActionPreference = 'Stop'
if (-not (Test-Path 'pom.xml')) { throw 'Run from services/pricing-service.' }
if (-not (Test-Path 'api/openapi/price-list-bulk.yaml')) { throw 'Missing api/openapi/price-list-bulk.yaml. Extract Batch 9A first.' }
if (-not (Test-Path 'src/main/resources/application.yaml')) { throw 'Missing application.yaml.' }
$pomPath = (Resolve-Path 'pom.xml').Path
$yamlPath = (Resolve-Path 'src/main/resources/application.yaml').Path
Copy-Item $pomPath "$pomPath.before-bulk" -Force
Copy-Item $yamlPath "$yamlPath.before-bulk" -Force
[xml]$doc = Get-Content -LiteralPath $pomPath -Raw
$ns = New-Object System.Xml.XmlNamespaceManager($doc.NameTable)
$ns.AddNamespace('m','http://maven.apache.org/POM/4.0.0')
$plugin = $doc.SelectSingleNode('//m:plugin[m:artifactId="openapi-generator-maven-plugin"]',$ns)
if ($null -eq $plugin) { throw 'OpenAPI Generator plugin not found; POM unchanged except backup.' }
$executions = $plugin.SelectSingleNode('m:executions',$ns)
if ($null -eq $executions) { throw 'No OpenAPI Generator executions found.' }
$existing = $executions.SelectSingleNode('m:execution[m:id="generate-price-list-bulk"]',$ns)
if ($null -eq $existing) {
    $template = $executions.SelectSingleNode('m:execution[m:id="generate-price-resolution"]',$ns)
    if ($null -eq $template) { throw 'Expected generate-price-resolution execution not found.' }
    $clone = $template.CloneNode($true)
    $clone.SelectSingleNode('m:id',$ns).InnerText = 'generate-price-list-bulk'
    $cfg = $clone.SelectSingleNode('m:configuration',$ns)
    $cfg.SelectSingleNode('m:inputSpec',$ns).InnerText = '${project.basedir}/api/openapi/price-list-bulk.yaml'
    $cfg.SelectSingleNode('m:output',$ns).InnerText = '${project.build.directory}/generated-sources/openapi/price-list-bulk'
    $cfg.SelectSingleNode('m:apiPackage',$ns).InnerText = 'com.nexcart.pricing_service.generated.bulk.api'
    $cfg.SelectSingleNode('m:modelPackage',$ns).InnerText = 'com.nexcart.pricing_service.generated.bulk.model'
    [void]$executions.AppendChild($clone)
    $doc.Save($pomPath)
    Write-Host 'Added bulk generator execution.'
} else { Write-Host 'Bulk generator execution already exists.' }
$yaml = [System.IO.File]::ReadAllText($yamlPath)
if ($yaml -notmatch '/openapi/price-list-bulk\.yaml') {
    $needle = '        url: /openapi/price-resolution.yaml'
    if (-not $yaml.Contains($needle)) { throw 'Could not find existing Swagger price-resolution URL. Add bulk URL manually under springdoc.swagger-ui.urls.' }
    $yaml = $yaml.Replace($needle, $needle + "`r`n      - name: Pricing - Bulk Entries`r`n        url: /openapi/price-list-bulk.yaml")
    [System.IO.File]::WriteAllText($yamlPath, $yaml, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host 'Added Swagger bulk dropdown.'
} else { Write-Host 'Swagger bulk dropdown already exists.' }
Write-Host 'Registration complete. Run mvn clean generate-sources -DskipTests.'
