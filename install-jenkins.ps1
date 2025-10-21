# Download Jenkins.war
$jenkinsUrl = "https://get.jenkins.io/war-stable/latest/jenkins.war"
$outputPath = "jenkins.war"

Write-Host "Downloading Jenkins..."
Invoke-WebRequest -Uri $jenkinsUrl -OutFile $outputPath

# Create a batch file to start Jenkins
$batchContent = @"
@echo off
echo Starting Jenkins...
java -jar jenkins.war --httpPort=8080
"@

Set-Content -Path "start-jenkins.bat" -Value $batchContent

Write-Host "Jenkins has been downloaded successfully!"
Write-Host "To start Jenkins:"
Write-Host "1. Double click on 'start-jenkins.bat'"
Write-Host "2. Open your browser and navigate to http://localhost:8080"
Write-Host "3. Follow the initial setup instructions in your browser"