package com.example.finalexamdictionary.service;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Text-to-Speech service for pronouncing IT terms.
 * Uses Android's built-in TTS engine with US English locale.
 */
public class TextToSpeechService {

    private static final String TAG = "TextToSpeechService";
    private static final String UTTERANCE_ID = "ITDictionaryTTS";

    // Static map of pronunciation mappings
    private static final Map<String, String> PRONUNCIATION_MAP = createPronunciationMap();

    private TextToSpeech tts;
    private boolean isInitialized = false;
    private OnTTSCompleteListener completionListener;

    /**
     * Callback interface for TTS completion
     */
    public interface OnTTSCompleteListener {
        void onTTSComplete();
        void onTTSError(String error);
    }

    /**
     * Initialize TTS engine
     * @param context Application context
     */
    public TextToSpeechService(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || 
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e(TAG, "English US language not supported");
                    isInitialized = false;
                } else {
                    isInitialized = true;
                    setupUtteranceListener();
                }
            } else {
                Log.e(TAG, "TTS initialization failed");
                isInitialized = false;
            }
        });
    }

    /**
     * Set up utterance progress listener
     */
    private void setupUtteranceListener() {
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                // Speech started
            }

            @Override
            public void onDone(String utteranceId) {
                if (completionListener != null) {
                    completionListener.onTTSComplete();
                }
            }

            @Override
            public void onError(String utteranceId) {
                if (completionListener != null) {
                    completionListener.onTTSError("Speech synthesis error");
                }
            }
        });
    }

    /**
     * Create pronunciation mapping for IT abbreviations
     */
    private static Map<String, String> createPronunciationMap() {
        Map<String, String> map = new HashMap<>();
        
        // Core IT abbreviations
        map.put("(?i)\\bAPI\\b", "A P I");
        map.put("(?i)\\bHTML\\b", "H T M L");
        map.put("(?i)\\bCSS\\b", "C S S");
        map.put("(?i)\\bSQL\\b", "S Q L");
        map.put("(?i)\\bJSON\\b", "Jayson");
        map.put("(?i)\\bXML\\b", "X M L");
        map.put("(?i)\\bHTTP\\b", "H T T P");
        map.put("(?i)\\bHTTPS\\b", "H T T P S");
        map.put("(?i)\\bURL\\b", "U R L");
        map.put("(?i)\\bURI\\b", "U R I");
        map.put("(?i)\\bTCP\\b", "T C P");
        map.put("(?i)\\bUDP\\b", "U D P");
        map.put("(?i)\\bIP\\b", "I P");
        map.put("(?i)\\bIPv4\\b", "I P v 4");
        map.put("(?i)\\bIPv6\\b", "I P v 6");
        map.put("(?i)\\bDNS\\b", "D N S");
        map.put("(?i)\\bVPN\\b", "V P N");
        map.put("(?i)\\bLAN\\b", "L A N");
        map.put("(?i)\\bWAN\\b", "W A N");
        map.put("(?i)\\bSSH\\b", "S S H");
        map.put("(?i)\\bSSL\\b", "S S L");
        map.put("(?i)\\bTLS\\b", "T L S");
        map.put("(?i)\\bFTP\\b", "F T P");
        map.put("(?i)\\bSFTP\\b", "S F T P");
        map.put("(?i)\\bFTPS\\b", "F T P S");
        
        // Development tools
        map.put("(?i)\\bSDK\\b", "S D K");
        map.put("(?i)\\bIDE\\b", "I D E");
        map.put("(?i)\\bUI\\b", "U I");
        map.put("(?i)\\bUX\\b", "U X");
        map.put("(?i)\\bGUI\\b", "G U I");
        map.put("(?i)\\bCLI\\b", "C L I");
        map.put("(?i)\\bDOM\\b", "D O M");
        map.put("(?i)\\bSEO\\b", "S E O");
        map.put("(?i)\\bCMS\\b", "C M S");
        map.put("(?i)\\bCDN\\b", "C D N");
        map.put("(?i)\\bCMS\\b", "C M S");
        
        // Hardware
        map.put("(?i)\\bRAM\\b", "RAM");
        map.put("(?i)\\bROM\\b", "ROM");
        map.put("(?i)\\bCPU\\b", "C P U");
        map.put("(?i)\\bGPU\\b", "G P U");
        map.put("(?i)\\bSSD\\b", "S S D");
        map.put("(?i)\\bHDD\\b", "H D D");
        map.put("(?i)\\bUSB\\b", "U S B");
        map.put("(?i)\\bHDMI\\b", "H D M I");
        map.put("(?i)\\bVGA\\b", "V G A");
        map.put("(?i)\\bDVI\\b", "D V I");
        map.put("(?i)\\bLCD\\b", "L C D");
        map.put("(?i)\\bLED\\b", "L E D");
        map.put("(?i)\\bBIOS\\b", "Bios");
        map.put("(?i)\\bUEFI\\b", "U E F I");
        
        // Programming concepts
        map.put("(?i)\\bOOP\\b", "O O P");
        map.put("(?i)\\bMVC\\b", "M V C");
        map.put("(?i)\\bMVVM\\b", "M V V M");
        map.put("(?i)\\bREST\\b", "Rest");
        map.put("(?i)\\bSOAP\\b", "Soap");
        map.put("(?i)\\bCRUD\\b", "Crud");
        map.put("(?i)\\bAJAX\\b", "Ajax");
        map.put("(?i)\\bCI/CD\\b", "C I C D");
        
        // Cloud services
        map.put("(?i)\\bSaaS\\b", "Sass");
        map.put("(?i)\\bPaaS\\b", "Pass");
        map.put("(?i)\\bIaaS\\b", "Iass");
        map.put("(?i)\\bFaaS\\b", "Fass");
        map.put("(?i)\\bDaaS\\b", "Dass");
        
        // Emerging tech
        map.put("(?i)\\bIoT\\b", "I O T");
        map.put("(?i)\\bAI\\b", "A I");
        map.put("(?i)\\bML\\b", "M L");
        map.put("(?i)\\bNLP\\b", "N L P");
        map.put("(?i)\\bAR\\b", "A R");
        map.put("(?i)\\bVR\\b", "V R");
        map.put("(?i)\\bMR\\b", "M R");
        map.put("(?i)\\bXR\\b", "X R");
        map.put("(?i)\\bDL\\b", "D L");
        map.put("(?i)\\bNN\\b", "N N");
        map.put("(?i)\\bCNN\\b", "C N N");
        map.put("(?i)\\bRNN\\b", "R N N");
        map.put("(?i)\\bLLM\\b", "L L M");
        map.put("(?i)\\bGPT\\b", "G P T");
        
        // Security
        map.put("(?i)\\bJWT\\b", "J W T");
        map.put("(?i)\\bOAuth\\b", "O Auth");
        map.put("(?i)\\bOIDC\\b", "O I D C");
        map.put("(?i)\\bSAML\\b", "Samel");
        map.put("(?i)\\bSSO\\b", "S S O");
        map.put("(?i)\\bMFA\\b", "M F A");
        map.put("(?i)\\b2FA\\b", "2 F A");
        map.put("(?i)\\bXSS\\b", "X S S");
        map.put("(?i)\\bCSRF\\b", "C S R F");
        map.put("(?i)\\bCORS\\b", "C O R S");
        map.put("(?i)\\bDDoS\\b", "D dos");
        map.put("(?i)\\bMITM\\b", "M I T M");
        map.put("(?i)\\bWAF\\b", "W A F");
        map.put("(?i)\\bIDS\\b", "I D S");
        map.put("(?i)\\bIPS\\b", "I P S");
        map.put("(?i)\\bSIEM\\b", "Seem");
        
        // Data formats
        map.put("(?i)\\bASCII\\b", "Ass key");
        map.put("(?i)\\bUTF-8\\b", "U T F 8");
        map.put("(?i)\\bUTF\\b", "U T F");
        map.put("(?i)\\bBCD\\b", "B C D");
        map.put("(?i)\\bEBCDIC\\b", "E B C D I C");
        map.put("(?i)\\bCSV\\b", "C S V");
        map.put("(?i)\\bTSV\\b", "T S V");
        map.put("(?i)\\bYAML\\b", "Yamel");
        map.put("(?i)\\bTOML\\b", "Tommel");
        map.put("(?i)\\bINI\\b", "I N I");
        map.put("(?i)\\bBLOB\\b", "Blob");
        map.put("(?i)\\bCLOB\\b", "Clob");
        
        // Image formats
        map.put("(?i)\\bGIF\\b", "Gif");
        map.put("(?i)\\bJPEG\\b", "Jay peg");
        map.put("(?i)\\bJPG\\b", "J P G");
        map.put("(?i)\\bPNG\\b", "P N G");
        map.put("(?i)\\bSVG\\b", "S V G");
        map.put("(?i)\\bBMP\\b", "B M P");
        map.put("(?i)\\bTIFF\\b", "Tiff");
        map.put("(?i)\\bRAW\\b", "Raw");
        map.put("(?i)\\bHEIF\\b", "H E I F");
        map.put("(?i)\\bWebP\\b", "Web P");
        
        // Document formats
        map.put("(?i)\\bPDF\\b", "P D F");
        map.put("(?i)\\bDOC\\b", "Doc");
        map.put("(?i)\\bDOCX\\b", "Doc X");
        map.put("(?i)\\bXLS\\b", "X L S");
        map.put("(?i)\\bXLSX\\b", "X L S X");
        map.put("(?i)\\bPPT\\b", "P P T");
        map.put("(?i)\\bPPTX\\b", "P P T X");
        map.put("(?i)\\bODT\\b", "O D T");
        map.put("(?i)\\bODS\\b", "O D S");
        map.put("(?i)\\bODP\\b", "O D P");
        map.put("(?i)\\bRTF\\b", "R T F");
        map.put("(?i)\\bTXT\\b", "Text");
        
        // Network
        map.put("(?i)\\bMAC\\b", "M A C");
        map.put("(?i)\\bNAT\\b", "N A T");
        map.put("(?i)\\bDHCP\\b", "D H C P");
        map.put("(?i)\\bARP\\b", "A R P");
        map.put("(?i)\\bICMP\\b", "I C M P");
        map.put("(?i)\\bIGMP\\b", "I G M P");
        map.put("(?i)\\bBGP\\b", "B G P");
        map.put("(?i)\\bOSPF\\b", "O S P F");
        map.put("(?i)\\bRIP\\b", "R I P");
        map.put("(?i)\\bVLAN\\b", "V LAN");
        map.put("(?i)\\bWLAN\\b", "W LAN");
        map.put("(?i)\\bWPAN\\b", "W PAN");
        map.put("(?i)\\bMAN\\b", "M A N");
        map.put("(?i)\\bPAN\\b", "P A N");
        map.put("(?i)\\bSAN\\b", "S A N");
        map.put("(?i)\\bNAS\\b", "N A S");
        map.put("(?i)\\bDAS\\b", "D A S");
        
        // Wireless
        map.put("(?i)\\bWIFI\\b", "Wi Fi");
        map.put("(?i)\\bWi-Fi\\b", "Wi Fi");
        map.put("(?i)\\bBluetooth\\b", "Bluetooth");
        map.put("(?i)\\bNFC\\b", "N F C");
        map.put("(?i)\\bRFID\\b", "R F I D");
        map.put("(?i)\\bZigbee\\b", "Zigbee");
        map.put("(?i)\\bZ-Wave\\b", "Z Wave");
        map.put("(?i)\\bLoRa\\b", "Lo Ra");
        map.put("(?i)\\bNB-IoT\\b", "N B I O T");
        map.put("(?i)\\bLTE\\b", "L T E");
        map.put("(?i)\\b4G\\b", "4 G");
        map.put("(?i)\\b5G\\b", "5 G");
        map.put("(?i)\\bGPRS\\b", "G P R S");
        map.put("(?i)\\bEDGE\\b", "Edge");
        map.put("(?i)\\bUMTS\\b", "U M T S");
        map.put("(?i)\\bHSPA\\b", "H S P A");
        map.put("(?i)\\bHSPA+\\b", "H S P A plus");
        
        // Version control
        map.put("(?i)\\bGit\\b", "Git");
        map.put("(?i)\\bGitHub\\b", "Git Hub");
        map.put("(?i)\\bGitLab\\b", "Git Lab");
        map.put("(?i)\\bBitbucket\\b", "Bit Bucket");
        map.put("(?i)\\bSVN\\b", "S V N");
        map.put("(?i)\\bCVS\\b", "C V S");
        map.put("(?i)\\bMercurial\\b", "Mercurial");
        map.put("(?i)\\bPerforce\\b", "Perforce");
        map.put("(?i)\\bTFVC\\b", "T F V C");
        
        // DevOps tools
        map.put("(?i)\\bDocker\\b", "Docker");
        map.put("(?i)\\bKubernetes\\b", "Koo ber net ees");
        map.put("(?i)\\bK8s\\b", "K 8 s");
        map.put("(?i)\\bHelm\\b", "Helm");
        map.put("(?i)\\bJenkins\\b", "Jenkins");
        map.put("(?i)\\bTravis\\b", "Travis");
        map.put("(?i)\\bCircleCI\\b", "Circle C I");
        map.put("(?i)\\bGitHub Actions\\b", "Git Hub Actions");
        map.put("(?i)\\bGitLab CI\\b", "Git Lab C I");
        map.put("(?i)\\bTeamCity\\b", "Team City");
        map.put("(?i)\\bBamboo\\b", "Bamboo");
        map.put("(?i)\\bAnsible\\b", "Ansible");
        map.put("(?i)\\bPuppet\\b", "Puppet");
        map.put("(?i)\\bChef\\b", "Chef");
        map.put("(?i)\\bTerraform\\b", "Terraform");
        map.put("(?i)\\bPulumi\\b", "Pulumi");
        map.put("(?i)\\bVagrant\\b", "Vagrant");
        map.put("(?i)\\bNomad\\b", "Nomad");
        map.put("(?i)\\bConsul\\b", "Consul");
        map.put("(?i)\\bVault\\b", "Vault");
        
        // Frontend frameworks
        map.put("(?i)\\bReact\\b", "React");
        map.put("(?i)\\bReactJS\\b", "React J S");
        map.put("(?i)\\bAngular\\b", "Angular");
        map.put("(?i)\\bVue\\b", "View");
        map.put("(?i)\\bVueJS\\b", "View J S");
        map.put("(?i)\\bSvelte\\b", "Svelte");
        map.put("(?i)\\bEmber\\b", "Ember");
        map.put("(?i)\\bBackbone\\b", "Backbone");
        map.put("(?i)\\bKnockout\\b", "Knockout");
        map.put("(?i)\\bPolymer\\b", "Polymer");
        map.put("(?i)\\bLit\\b", "Lit");
        map.put("(?i)\\bPreact\\b", "Preact");
        map.put("(?i)\\bAlpine\\b", "Alpine");
        map.put("(?i)\\bHTMX\\b", "H T M X");
        map.put("(?i)\\bStimulus\\b", "Stimulus");
        
        // Backend frameworks
        map.put("(?i)\\bNode\\.js\\b", "Node J S");
        map.put("(?i)\\bExpress\\.js\\b", "Express J S");
        map.put("(?i)\\bNext\\.js\\b", "Next J S");
        map.put("(?i)\\bNuxt\\.js\\b", "Nuxt J S");
        map.put("(?i)\\bNestJS\\b", "Nest J S");
        map.put("(?i)\\bFastify\\b", "Fastify");
        map.put("(?i)\\bKoa\\b", "Koa");
        map.put("(?i)\\bHapi\\b", "Hapi");
        map.put("(?i)\\bSails\\.js\\b", "Sails J S");
        map.put("(?i)\\bMeteor\\b", "Meteor");
        map.put("(?i)\\bDjango\\b", "Django");
        map.put("(?i)\\bFlask\\b", "Flask");
        map.put("(?i)\\bFastAPI\\b", "Fast A P I");
        map.put("(?i)\\bRails\\b", "Rails");
        map.put("(?i)\\bLaravel\\b", "Laravel");
        map.put("(?i)\\bSymfony\\b", "Symfony");
        map.put("(?i)\\bSpring\\b", "Spring");
        map.put("(?i)\\bSpring Boot\\b", "Spring Boot");
        map.put("(?i)\\bASP\\.NET\\b", "A S P dot net");
        map.put("(?i)\\bASP\\b", "A S P");
        
        // Languages
        map.put("(?i)\\bTypeScript\\b", "Type Script");
        map.put("(?i)\\bJavaScript\\b", "Java Script");
        map.put("(?i)\\bPython\\b", "Python");
        map.put("(?i)\\bJava\\b", "Java");
        map.put("(?i)\\bC\\+\\+\\b", "C plus plus");
        map.put("(?i)\\bC#\\b", "C sharp");
        map.put("(?i)\\bGo\\b", "Go");
        map.put("(?i)\\bGolang\\b", "Go lang");
        map.put("(?i)\\bRust\\b", "Rust");
        map.put("(?i)\\bKotlin\\b", "Kotlin");
        map.put("(?i)\\bSwift\\b", "Swift");
        map.put("(?i)\\bPHP\\b", "P H P");
        map.put("(?i)\\bRuby\\b", "Ruby");
        map.put("(?i)\\bPerl\\b", "Perl");
        map.put("(?i)\\bR\\b", "R");
        map.put("(?i)\\bMATLAB\\b", "Matlab");
        map.put("(?i)\\bScala\\b", "Scala");
        map.put("(?i)\\bGroovy\\b", "Groovy");
        map.put("(?i)\\bClojure\\b", "Clojure");
        map.put("(?i)\\bHaskell\\b", "Haskell");
        map.put("(?i)\\bErlang\\b", "Erlang");
        map.put("(?i)\\bElixir\\b", "Elixir");
        map.put("(?i)\\bF#\\b", "F sharp");
        map.put("(?i)\\bDart\\b", "Dart");
        map.put("(?i)\\bJulia\\b", "Julia");
        map.put("(?i)\\bLua\\b", "Lua");
        map.put("(?i)\\bBash\\b", "Bash");
        map.put("(?i)\\bPowerShell\\b", "Power Shell");
        map.put("(?i)\\bShell\\b", "Shell");
        
        // Libraries
        map.put("(?i)\\bjQuery\\b", "J Query");
        map.put("(?i)\\bRedux\\b", "Redux");
        map.put("(?i)\\bMobX\\b", "Mob X");
        map.put("(?i)\\bRxJS\\b", "R X J S");
        map.put("(?i)\\bLodash\\b", "Lodash");
        map.put("(?i)\\bUnderscore\\.js\\b", "Underscore J S");
        map.put("(?i)\\bMoment\\.js\\b", "Moment J S");
        map.put("(?i)\\bDay\\.js\\b", "Day J S");
        map.put("(?i)\\bdate-fns\\b", "date f n s");
        map.put("(?i)\\bAxios\\b", "Axios");
        map.put("(?i)\\bFetch\\b", "Fetch");
        map.put("(?i)\\bD3\\.js\\b", "D 3 J S");
        map.put("(?i)\\bThree\\.js\\b", "Three J S");
        map.put("(?i)\\bChart\\.js\\b", "Chart J S");
        map.put("(?i)\\bECharts\\b", "E Charts");
        map.put("(?i)\\bHighcharts\\b", "Highcharts");
        map.put("(?i)\\bPlotly\\.js\\b", "Plotly J S");
        map.put("(?i)\\bLeaflet\\b", "Leaflet");
        map.put("(?i)\\bOpenLayers\\b", "Open Layers");
        map.put("(?i)\\bMapbox\\b", "Mapbox");
        map.put("(?i)\\bCesiumJS\\b", "Cesium J S");
        map.put("(?i)\\bVideo\\.js\\b", "Video J S");
        map.put("(?i)\\bPlyr\\b", "Plyr");
        map.put("(?i)\\bHls\\.js\\b", "H L S J S");
        map.put("(?i)\\bDash\\.js\\b", "Dash J S");
        map.put("(?i)\\bShaka Player\\b", "Shaka Player");
        
        // Testing
        map.put("(?i)\\bJest\\b", "Jest");
        map.put("(?i)\\bMocha\\b", "Mocha");
        map.put("(?i)\\bChai\\b", "Chai");
        map.put("(?i)\\bJasmine\\b", "Jasmine");
        map.put("(?i)\\bKarma\\b", "Karma");
        map.put("(?i)\\bCypress\\b", "Cypress");
        map.put("(?i)\\bSelenium\\b", "Selenium");
        map.put("(?i)\\bWebDriver\\b", "Web Driver");
        map.put("(?i)\\bPlaywright\\b", "Playwright");
        map.put("(?i)\\bPuppeteer\\b", "Puppeteer");
        map.put("(?i)\\bNightwatch\\b", "Nightwatch");
        map.put("(?i)\\bProtractor\\b", "Protractor");
        map.put("(?i)\\bEnzyme\\b", "Enzyme");
        map.put("(?i)\\bReact Testing Library\\b", "React Testing Library");
        map.put("(?i)\\bVue Test Utils\\b", "Vue Test Utils");
        map.put("(?i)\\bJUnit\\b", "J Unit");
        map.put("(?i)\\bTestNG\\b", "Test N G");
        map.put("(?i)\\bMockito\\b", "Mockito");
        map.put("(?i)\\bPowerMock\\b", "Power Mock");
        map.put("(?i)\\bEasyMock\\b", "Easy Mock");
        map.put("(?i)\\bJMockit\\b", "J Mockit");
        map.put("(?i)\\bSpock\\b", "Spock");
        map.put("(?i)\\bCucumber\\b", "Cucumber");
        map.put("(?i)\\bGherkin\\b", "Gherkin");
        map.put("(?i)\\bRSpec\\b", "R Spec");
        map.put("(?i)\\bMinitest\\b", "Minitest");
        map.put("(?i)\\bpytest\\b", "P Y test");
        map.put("(?i)\\bunittest\\b", "unit test");
        map.put("(?i)\\bdoctest\\b", "doc test");
        map.put("(?i)\\bnose\\b", "nose");
        map.put("(?i)\\bnose2\\b", "nose 2");
        
        // Databases
        map.put("(?i)\\bMongoDB\\b", "Mongo D B");
        map.put("(?i)\\bPostgreSQL\\b", "Post gres Q L");
        map.put("(?i)\\bMySQL\\b", "My S Q L");
        map.put("(?i)\\bSQLite\\b", "S Q Lite");
        map.put("(?i)\\bRedis\\b", "Redis");
        map.put("(?i)\\bCassandra\\b", "Cassandra");
        map.put("(?i)\\bCouchDB\\b", "Couch D B");
        map.put("(?i)\\bDynamoDB\\b", "Dynamo D B");
        map.put("(?i)\\bFirestore\\b", "Fire Store");
        map.put("(?i)\\bElasticsearch\\b", "Elastic Search");
        map.put("(?i)\\bSolr\\b", "Solr");
        map.put("(?i)\\bLucene\\b", "Lucene");
        map.put("(?i)\\bNeo4j\\b", "Neo 4 j");
        map.put("(?i)\\bArangoDB\\b", "Arango D B");
        map.put("(?i)\\bOrientDB\\b", "Orient D B");
        map.put("(?i)\\bCouchbase\\b", "Couchbase");
        map.put("(?i)\\bMariaDB\\b", "Maria D B");
        map.put("(?i)\\bCockroachDB\\b", "Cockroach D B");
        map.put("(?i)\\bTiDB\\b", "T I D B");
        map.put("(?i)\\bYugabyteDB\\b", "Yugabyte D B");
        map.put("(?i)\\bVitess\\b", "Vitess");
        map.put("(?i)\\bPlanetScale\\b", "Planet Scale");
        map.put("(?i)\\bFaunaDB\\b", "Fauna D B");
        map.put("(?i)\\bHasura\\b", "Hasura");
        map.put("(?i)\\bPrisma\\b", "Prisma");
        map.put("(?i)\\bSequelize\\b", "Sequelize");
        map.put("(?i)\\bTypeORM\\b", "Type O R M");
        map.put("(?i)\\bMikroORM\\b", "Mikro O R M");
        map.put("(?i)\\bHibernate\\b", "Hibernate");
        map.put("(?i)\\bJPA\\b", "J P A");
        map.put("(?i)\\bEntity Framework\\b", "Entity Framework");
        map.put("(?i)\\bEF Core\\b", "E F Core");
        map.put("(?i)\\bDapper\\b", "Dapper");
        map.put("(?i)\\bNHibernate\\b", "N Hibernate");
        map.put("(?i)\\bActive Record\\b", "Active Record");
        map.put("(?i)\\bDataMapper\\b", "Data Mapper");
        map.put("(?i)\\bRepository\\b", "Repository");
        map.put("(?i)\\bUnit of Work\\b", "Unit of Work");
        map.put("(?i)\\bIdentity Map\\b", "Identity Map");
        map.put("(?i)\\bLazy Loading\\b", "Lazy Loading");
        map.put("(?i)\\bEager Loading\\b", "Eager Loading");
        map.put("(?i)\\bN\\+1\\b", "N plus 1");
        
        // Cloud providers
        map.put("(?i)\\bAWS\\b", "A W S");
        map.put("(?i)\\bGCP\\b", "G C P");
        map.put("(?i)\\bAzure\\b", "Azure");
        map.put("(?i)\\bIBM Cloud\\b", "I B M Cloud");
        map.put("(?i)\\bOracle Cloud\\b", "Oracle Cloud");
        map.put("(?i)\\bAlibaba Cloud\\b", "Alibaba Cloud");
        map.put("(?i)\\bTencent Cloud\\b", "Tencent Cloud");
        map.put("(?i)\\bDigitalOcean\\b", "Digital Ocean");
        map.put("(?i)\\bLinode\\b", "Linode");
        map.put("(?i)\\bVultr\\b", "Vultr");
        map.put("(?i)\\bHeroku\\b", "Heroku");
        map.put("(?i)\\bNetlify\\b", "Netlify");
        map.put("(?i)\\bVercel\\b", "Vercel");
        map.put("(?i)\\bSurge\\.sh\\b", "Surge dot s h");
        map.put("(?i)\\bRender\\b", "Render");
        map.put("(?i)\\bRailway\\b", "Railway");
        map.put("(?i)\\bFly\\.io\\b", "Fly dot i o");
        map.put("(?i)\\bClever Cloud\\b", "Clever Cloud");
        map.put("(?i)\\bPlatform\\.sh\\b", "Platform dot s h");
        map.put("(?i)\\bFirebase\\b", "Fire Base");
        map.put("(?i)\\bSupabase\\b", "Supa Base");
        map.put("(?i)\\bAppwrite\\b", "Appwrite");
        map.put("(?i)\\bParse\\b", "Parse");
        map.put("(?i)\\bBack4App\\b", "Back 4 App");
        map.put("(?i)\\bNhost\\b", "N host");
        map.put("(?i)\\b8base\\b", "8 base");
        map.put("(?i)\\bAWS Amplify\\b", "A W S Amplify");
        map.put("(?i)\\bCloudflare\\b", "Cloudflare");
        map.put("(?i)\\bFastly\\b", "Fastly");
        map.put("(?i)\\bAkamai\\b", "Akamai");
        map.put("(?i)\\bCloudFront\\b", "Cloud Front");
        map.put("(?i)\\bS3\\b", "S 3");
        map.put("(?i)\\bEC2\\b", "E C 2");
        map.put("(?i)\\bRDS\\b", "R D S");
        map.put("(?i)\\bLambda\\b", "Lambda");
        map.put("(?i)\\bECS\\b", "E C S");
        map.put("(?i)\\bEKS\\b", "E K S");
        map.put("(?i)\\bFargate\\b", "Fargate");
        map.put("(?i)\\bSQS\\b", "S Q S");
        map.put("(?i)\\bSNS\\b", "S N S");
        map.put("(?i)\\bEventBridge\\b", "Event Bridge");
        map.put("(?i)\\bStep Functions\\b", "Step Functions");
        map.put("(?i)\\bAPI Gateway\\b", "A P I Gateway");
        map.put("(?i)\\bAppSync\\b", "App Sync");
        map.put("(?i)\\bCognito\\b", "Cognito");
        map.put("(?i)\\bIAM\\b", "I A M");
        map.put("(?i)\\bCloudWatch\\b", "Cloud Watch");
        map.put("(?i)\\bX-Ray\\b", "X Ray");
        map.put("(?i)\\bCloudTrail\\b", "Cloud Trail");
        map.put("(?i)\\bConfig\\b", "Config");
        map.put("(?i)\\bCloudFormation\\b", "Cloud Formation");
        map.put("(?i)\\bCDK\\b", "C D K");
        map.put("(?i)\\bSAM\\b", "S A M");
        map.put("(?i)\\bServerless\\b", "Serverless");
        map.put("(?i)\\bChalice\\b", "Chalice");
        map.put("(?i)\\bZappa\\b", "Zappa");
        map.put("(?i)\\bArchitect\\b", "Architect");
        map.put("(?i)\\bClaudia\\.js\\b", "Claudia J S");
        map.put("(?i)\\bOpenFaaS\\b", "Open Fass");
        map.put("(?i)\\bKubeless\\b", "Kubeless");
        map.put("(?i)\\bFission\\b", "Fission");
        map.put("(?i)\\bKnative\\b", "Knative");
        map.put("(?i)\\bCloudEvents\\b", "Cloud Events");
        map.put("(?i)\\bAsyncAPI\\b", "Async A P I");
        map.put("(?i)\\bOpenAPI\\b", "Open A P I");
        map.put("(?i)\\bSwagger\\b", "Swagger");
        map.put("(?i)\\bPostman\\b", "Postman");
        map.put("(?i)\\bInsomnia\\b", "Insomnia");
        map.put("(?i)\\bHoppscotch\\b", "Hoppscotch");
        map.put("(?i)\\bHTTPie\\b", "H T T P i e");
        map.put("(?i)\\bcURL\\b", "c u r l");
        map.put("(?i)\\bwget\\b", "w get");
        
        // Java ecosystem
        map.put("(?i)\\bJVM\\b", "J V M");
        map.put("(?i)\\bJDK\\b", "J D K");
        map.put("(?i)\\bJRE\\b", "J R E");
        map.put("(?i)\\bJAR\\b", "Jar");
        map.put("(?i)\\bWAR\\b", "War");
        map.put("(?i)\\bEAR\\b", "Ear");
        map.put("(?i)\\bMANIFEST\\.MF\\b", "Manifest dot M F");
        map.put("(?i)\\bCLASSPATH\\b", "Class Path");
        map.put("(?i)\\bMODULEPATH\\b", "Module Path");
        map.put("(?i)\\bJPMS\\b", "J P M S");
        map.put("(?i)\\bJigsaw\\b", "Jigsaw");
        map.put("(?i)\\bOSGi\\b", "O S G i");
        map.put("(?i)\\bJPMS\\b", "J P M S");
        map.put("(?i)\\bJMOD\\b", "J M O D");
        map.put("(?i)\\bJLink\\b", "J Link");
        map.put("(?i)\\bJPackage\\b", "J Package");
        map.put("(?i)\\bJDeps\\b", "J Deps");
        map.put("(?i)\\bJShell\\b", "J Shell");
        map.put("(?i)\\bJMC\\b", "J M C");
        map.put("(?i)\\bJFR\\b", "J F R");
        map.put("(?i)\\bJMX\\b", "J M X");
        map.put("(?i)\\bJNDI\\b", "J N D I");
        map.put("(?i)\\bJTA\\b", "J T A");
        map.put("(?i)\\bJTS\\b", "J T S");
        map.put("(?i)\\bJCA\\b", "J C A");
        map.put("(?i)\\bJAAS\\b", "J A A S");
        map.put("(?i)\\bJCE\\b", "J C E");
        map.put("(?i)\\bJSSE\\b", "J S S E");
        map.put("(?i)\\bJACC\\b", "J A C C");
        map.put("(?i)\\bJASPIC\\b", "J A S P I C");
        map.put("(?i)\\bJAX-RS\\b", "J A X R S");
        map.put("(?i)\\bJAX-WS\\b", "J A X W S");
        map.put("(?i)\\bJAXB\\b", "J A X B");
        map.put("(?i)\\bJSON-P\\b", "Jayson P");
        map.put("(?i)\\bJSON-B\\b", "Jayson B");
        map.put("(?i)\\bJPA\\b", "J P A");
        map.put("(?i)\\bCDI\\b", "C D I");
        map.put("(?i)\\bBean Validation\\b", "Bean Validation");
        map.put("(?i)\\bJTA\\b", "J T A");
        map.put("(?i)\\bJMS\\b", "J M S");
        map.put("(?i)\\bEJB\\b", "E J B");
        map.put("(?i)\\bJSP\\b", "J S P");
        map.put("(?i)\\bJSF\\b", "J S F");
        map.put("(?i)\\bJSTL\\b", "J S T L");
        map.put("(?i)\\bFacelets\\b", "Facelets");
        map.put("(?i)\\bPrimeFaces\\b", "Prime Faces");
        map.put("(?i)\\bRichFaces\\b", "Rich Faces");
        map.put("(?i)\\bIceFaces\\b", "Ice Faces");
        map.put("(?i)\\bMyFaces\\b", "My Faces");
        map.put("(?i)\\bOmniFaces\\b", "Omni Faces");
        map.put("(?i)\\bJoinFaces\\b", "Join Faces");
        map.put("(?i)\\bButterFaces\\b", "Butter Faces");
        map.put("(?i)\\bBootsFaces\\b", "Boots Faces");
        map.put("(?i)\\bHighFaces\\b", "High Faces");
        map.put("(?i)\\bAngularFaces\\b", "Angular Faces");
        map.put("(?i)\\bReactFaces\\b", "React Faces");
        map.put("(?i)\\bVueFaces\\b", "Vue Faces");
        map.put("(?i)\\bDeltaSpike\\b", "Delta Spike");
        map.put("(?i)\\bSeam\\b", "Seam");
        map.put("(?i)\\bWeld\\b", "Weld");
        map.put("(?i)\\bOpenWebBeans\\b", "Open Web Beans");
        map.put("(?i)\\bOWB\\b", "O W B");
        map.put("(?i)\\bCanDI\\b", "Can D I");
        map.put("(?i)\\bDeltaspike\\b", "Deltaspike");
        map.put("(?i)\\bMyBatis\\b", "My Batis");
        map.put("(?i)\\bQueryDSL\\b", "Query D S L");
        map.put("(?i)\\bJOOQ\\b", "J O O Q");
        map.put("(?i)\\bSpring\\b", "Spring");
        map.put("(?i)\\bSpring Boot\\b", "Spring Boot");
        map.put("(?i)\\bSpring MVC\\b", "Spring M V C");
        map.put("(?i)\\bSpring WebFlux\\b", "Spring Web Flux");
        map.put("(?i)\\bSpring Data\\b", "Spring Data");
        map.put("(?i)\\bSpring Security\\b", "Spring Security");
        map.put("(?i)\\bSpring Cloud\\b", "Spring Cloud");
        map.put("(?i)\\bSpring Batch\\b", "Spring Batch");
        map.put("(?i)\\bSpring Integration\\b", "Spring Integration");
        map.put("(?i)\\bSpring AMQP\\b", "Spring A M Q P");
        map.put("(?i)\\bSpring Kafka\\b", "Spring Kafka");
        map.put("(?i)\\bSpring LDAP\\b", "Spring L D A P");
        map.put("(?i)\\bSpring Session\\b", "Spring Session");
        map.put("(?i)\\bSpring HATEOAS\\b", "Spring H A T E O A S");
        map.put("(?i)\\bSpring REST Docs\\b", "Spring R E S T Docs");
        map.put("(?i)\\bSpring Auto REST Docs\\b", "Spring Auto R E S T Docs");
        map.put("(?i)\\bSpring GraphQL\\b", "Spring Graph Q L");
        map.put("(?i)\\bSpring AI\\b", "Spring A I");
        map.put("(?i)\\bSpring Modulith\\b", "Spring Modulith");
        map.put("(?i)\\bSpring Native\\b", "Spring Native");
        map.put("(?i)\\bSpring Boot DevTools\\b", "Spring Boot Dev Tools");
        map.put("(?i)\\bSpring Boot Actuator\\b", "Spring Boot Actuator");
        map.put("(?i)\\bSpring Boot Admin\\b", "Spring Boot Admin");
        map.put("(?i)\\bSpring Initializr\\b", "Spring Initializr");
        map.put("(?i)\\bSpring CLI\\b", "Spring C L I");
        map.put("(?i)\\bSpring Roo\\b", "Spring Roo");
        map.put("(?i)\\bSpring XD\\b", "Spring X D");
        map.put("(?i)\\bSpring Flo\\b", "Spring Flo");
        map.put("(?i)\\bSpring Statemachine\\b", "Spring Statemachine");
        map.put("(?i)\\bSpring Shell\\b", "Spring Shell");
        map.put("(?i)\\bSpring CredHub\\b", "Spring Cred Hub");
        map.put("(?i)\\bSpring Vault\\b", "Spring Vault");
        map.put("(?i)\\bSpring Config\\b", "Spring Config");
        map.put("(?i)\\bSpring Cloud Gateway\\b", "Spring Cloud Gateway");
        map.put("(?i)\\bSpring Cloud Config\\b", "Spring Cloud Config");
        map.put("(?i)\\bSpring Cloud Netflix\\b", "Spring Cloud Netflix");
        map.put("(?i)\\bSpring Cloud OpenFeign\\b", "Spring Cloud Open Feign");
        map.put("(?i)\\bSpring Cloud LoadBalancer\\b", "Spring Cloud Load Balancer");
        map.put("(?i)\\bSpring Cloud Circuit Breaker\\b", "Spring Cloud Circuit Breaker");
        map.put("(?i)\\bSpring Cloud Stream\\b", "Spring Cloud Stream");
        map.put("(?i)\\bSpring Cloud Task\\b", "Spring Cloud Task");
        map.put("(?i)\\bSpring Cloud Data Flow\\b", "Spring Cloud Data Flow");
        map.put("(?i)\\bSpring Cloud Skipper\\b", "Spring Cloud Skipper");
        map.put("(?i)\\bSpring Cloud Deployer\\b", "Spring Cloud Deployer");
        map.put("(?i)\\bSpring Cloud Function\\b", "Spring Cloud Function");
        map.put("(?i)\\bSpring Cloud App Broker\\b", "Spring Cloud App Broker");
        map.put("(?i)\\bSpring Cloud Connectors\\b", "Spring Cloud Connectors");
        map.put("(?i)\\bSpring Cloud Service Broker\\b", "Spring Cloud Service Broker");
        map.put("(?i)\\bSpring Cloud Kubernetes\\b", "Spring Cloud Kubernetes");
        map.put("(?i)\\bSpring Cloud Alibaba\\b", "Spring Cloud Alibaba");
        map.put("(?i)\\bSpring Cloud AWS\\b", "Spring Cloud A W S");
        map.put("(?i)\\bSpring Cloud Azure\\b", "Spring Cloud Azure");
        map.put("(?i)\\bSpring Cloud GCP\\b", "Spring Cloud G C P");
        map.put("(?i)\\bSpring Cloud IBM\\b", "Spring Cloud I B M");
        map.put("(?i)\\bSpring Cloud Oracle\\b", "Spring Cloud Oracle");
        map.put("(?i)\\bSpring Cloud Tencent\\b", "Spring Cloud Tencent");
        map.put("(?i)\\bSpring Cloud Huawei\\b", "Spring Cloud Huawei");
        map.put("(?i)\\bSpring Cloud Baidu\\b", "Spring Cloud Baidu");
        map.put("(?i)\\bMicronaut\\b", "Micronaut");
        map.put("(?i)\\bQuarkus\\b", "Quarkus");
        map.put("(?i)\\bHelidon\\b", "Helidon");
        map.put("(?i)\\bKtor\\b", "Ktor");
        map.put("(?i)\\bVert\\.x\\b", "Vert X");
        map.put("(?i)\\bRatpack\\b", "Ratpack");
        map.put("(?i)\\bJavalin\\b", "Javalin");
        map.put("(?i)\\bSpark\\b", "Spark");
        map.put("(?i)\\bDropwizard\\b", "Dropwizard");
        map.put("(?i)\\bJhipster\\b", "Jhipster");
        map.put("(?i)\\bJHipster\\b", "Jhipster");
        map.put("(?i)\\bOpen Liberty\\b", "Open Liberty");
        map.put("(?i)\\bThorntail\\b", "Thorntail");
        map.put("(?i)\\bWildFly\\b", "Wild Fly");
        map.put("(?i)\\bPayara\\b", "Payara");
        map.put("(?i)\\bTomEE\\b", "Tom E E");
        map.put("(?i)\\bGeronimo\\b", "Geronimo");
        map.put("(?i)\\bGlassFish\\b", "Glass Fish");
        map.put("(?i)\\bWebLogic\\b", "Web Logic");
        map.put("(?i)\\bWebSphere\\b", "Web Sphere");
        map.put("(?i)\\bJBoss\\b", "J Boss");
        map.put("(?i)\\bJetty\\b", "Jetty");
        map.put("(?i)\\bUndertow\\b", "Undertow");
        map.put("(?i)\\bNetty\\b", "Netty");
        map.put("(?i)\\bReactor\\b", "Reactor");
        map.put("(?i)\\bRxJava\\b", "R X Java");
        map.put("(?i)\\bProject Reactor\\b", "Project Reactor");
        map.put("(?i)\\bAkka\\b", "Akka");
        map.put("(?i)\\bPlay\\b", "Play");
        map.put("(?i)\\bLagom\\b", "Lagom");
        map.put("(?i)\\bAlpakka\\b", "Alpakka");
        map.put("(?i)\\bSlick\\b", "Slick");
        map.put("(?i)\\bDoobie\\b", "Doobie");
        map.put("(?i)\\bQuill\\b", "Quill");
        map.put("(?i)\\bExposed\\b", "Exposed");
        map.put("(?i)\\bKtorm\\b", "Ktorm");
        
        // Mobile
        map.put("(?i)\\biOS\\b", "i O S");
        map.put("(?i)\\bAndroid\\b", "Android");
        map.put("(?i)\\bReact Native\\b", "React Native");
        map.put("(?i)\\bFlutter\\b", "Flutter");
        map.put("(?i)\\bXamarin\\b", "Xamarin");
        map.put("(?i)\\bIonic\\b", "Ionic");
        map.put("(?i)\\bCordova\\b", "Cordova");
        map.put("(?i)\\bPhoneGap\\b", "Phone Gap");
        map.put("(?i)\\bNativeScript\\b", "Native Script");
        map.put("(?i)\\bSwiftUI\\b", "Swift U I");
        map.put("(?i)\\bJetpack Compose\\b", "Jetpack Compose");
        map.put("(?i)\\bUIKit\\b", "U I Kit");
        map.put("(?i)\\bAppKit\\b", "App Kit");
        map.put("(?i)\\bSwift\\b", "Swift");
        map.put("(?i)\\bObjective-C\\b", "Objective C");
        map.put("(?i)\\bKotlin\\b", "Kotlin");
        map.put("(?i)\\bJava\\b", "Java");
        map.put("(?i)\\bDart\\b", "Dart");
        
        // Desktop
        map.put("(?i)\\bElectron\\b", "Electron");
        map.put("(?i)\\bTauri\\b", "Tauri");
        map.put("(?i)\\bFlutter Desktop\\b", "Flutter Desktop");
        map.put("(?i)\\bQt\\b", "Qt");
        map.put("(?i)\\bGTK\\b", "G T K");
        map.put("(?i)\\bWPF\\b", "W P F");
        map.put("(?i)\\bWinForms\\b", "Win Forms");
        map.put("(?i)\\bMFC\\b", "M F C");
        map.put("(?i)\\bWin32\\b", "Win 32");
        map.put("(?i)\\bUWP\\b", "U W P");
        map.put("(?i)\\bMAUI\\b", "M A U I");
        map.put("(?i)\\bAvalonia\\b", "Avalonia");
        map.put("(?i)\\bUno\\b", "Uno");
        
        // Game dev
        map.put("(?i)\\bUnity\\b", "Unity");
        map.put("(?i)\\bUnreal\\b", "Unreal");
        map.put("(?i)\\bGodot\\b", "Godot");
        map.put("(?i)\\bGameMaker\\b", "Game Maker");
        map.put("(?i)\\bConstruct\\b", "Construct");
        map.put("(?i)\\bRPG Maker\\b", "R P G Maker");
        map.put("(?i)\\bTwine\\b", "Twine");
        map.put("(?i)\\bRen'Py\\b", "Ren Py");
        map.put("(?i)\\bPhaser\\b", "Phaser");
        map.put("(?i)\\bPixiJS\\b", "Pixi J S");
        map.put("(?i)\\bThree\\.js\\b", "Three J S");
        map.put("(?i)\\bBabylon\\.js\\b", "Babylon J S");
        map.put("(?i)\\bA-Frame\\b", "A Frame");
        map.put("(?i)\\bPlayCanvas\\b", "Play Canvas");
        map.put("(?i)\\bCocos2d\\b", "Cocos 2d");
        map.put("(?i)\\bCocos Creator\\b", "Cocos Creator");
        map.put("(?i)\\bDefold\\b", "Defold");
        map.put("(?i)\\bLove2D\\b", "Love 2 D");
        map.put("(?i)\\bMonoGame\\b", "Mono Game");
        map.put("(?i)\\bFNA\\b", "F N A");
        map.put("(?i)\\bStride\\b", "Stride");
        map.put("(?i)\\bFlax\\b", "Flax");
        map.put("(?i)\\bArmory\\b", "Armory");
        map.put("(?i)\\bBanshee\\b", "Banshee");
        map.put("(?i)\\bTorque\\b", "Torque");
        map.put("(?i)\\bO3DE\\b", "O 3 D E");
        map.put("(?i)\\bLumberyard\\b", "Lumberyard");
        map.put("(?i)\\bStingray\\b", "Stingray");
        map.put("(?i)\\bFrostbite\\b", "Frostbite");
        map.put("(?i)\\bSource\\b", "Source");
        map.put("(?i)\\bSource 2\\b", "Source 2");
        map.put("(?i)\\bid Tech\\b", "id Tech");
        map.put("(?i)\\bDoom\\b", "Doom");
        map.put("(?i)\\bQuake\\b", "Quake");
        map.put("(?i)\\bUnigine\\b", "Unigine");
        map.put("(?i)\\bEnscape\\b", "Enscape");
        map.put("(?i)\\bChaos Vantage\\b", "Chaos Vantage");
        map.put("(?i)\\bTwinmotion\\b", "Twinmotion");
        map.put("(?i)\\bLumion\\b", "Lumion");
        map.put("(?i)\\bD5 Render\\b", "D 5 Render");
        map.put("(?i)\\bMars\\b", "Mars");
        map.put("(?i)\\bAlice\\b", "Alice");
        
        return Collections.unmodifiableMap(map);
    }

    /**
     * Clean term for better TTS pronunciation
     */
    private String cleanTermForSpeech(String term) {
        String result = term;
        for (Map.Entry<String, String> entry : PRONUNCIATION_MAP.entrySet()) {
            result = result.replaceAll(entry.getKey(), entry.getValue());
        }
        return result;
    }

    /**
     * Speak a term name
     * @param term The term to speak
     */
    public void speak(String term) {
        if (isInitialized && tts != null) {
            // Clean the term for better pronunciation
            String cleanTerm = cleanTermForSpeech(term);
            
            // Speak with completion listener
            if (completionListener != null) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    tts.speak(cleanTerm, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID);
                }
            } else {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    tts.speak(cleanTerm, TextToSpeech.QUEUE_FLUSH, null, null);
                } else {
                    tts.speak(cleanTerm, TextToSpeech.QUEUE_FLUSH, null);
                }
            }
        }
    }

    /**
     * Stop speaking
     */
    public void stop() {
        if (tts != null) {
            tts.stop();
        }
    }

    /**
     * Check if TTS is initialized
     * @return true if ready to speak
     */
    public boolean isInitialized() {
        return isInitialized;
    }

    /**
     * Shutdown TTS engine
     */
    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }

    /**
     * Set completion listener
     * @param listener The listener to set
     */
    public void setOnTTSCompleteListener(OnTTSCompleteListener listener) {
        this.completionListener = listener;
    }
}
