import 'package:flutter/material.dart';
import 'sip_service.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});
  @override
  Widget build(BuildContext context) {
    return const MaterialApp(
      home: SipIntercomHome(),
    );
  }
}

class SipIntercomHome extends StatefulWidget {
  const SipIntercomHome({super.key});
  @override
  State<SipIntercomHome> createState() => _SipIntercomHomeState();
}

class _SipIntercomHomeState extends State<SipIntercomHome> {
  final SipService sipService = SipService();
  String status = 'Initializing...';
  int? currentCallId;

  @override
  void initState() {
    super.initState();
    _initSip();
  }

  Future<void> _initSip() async {
    await sipService.initialize();

    // Register
    await sipService.registerAccount(
      username: '1001',
      password: 'changeme123',
      domain: 'pbx.macrohat.co.uk',
    );

    // Listen for call state
    FlutterPjsip().setCallStateChangedListener((call) {
      setState(() {
        status = 'Call state: ${call.state}';
        currentCallId = call.id;
      });
    });

    // Listen for registration state
    FlutterPjsip().setRegistrationStateChangedListener((state) {
      setState(() {
        status = 'Registration: $state';
      });
    });
  }

  void _answerCall() {
    if (currentCallId != null) {
      sipService.answerCall(currentCallId!);
    }
  }

  void _hangUp() {
    if (currentCallId != null) {
      sipService.hangUpCall(currentCallId!);
      setState(() {
        status = 'Call ended';
        currentCallId = null;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('SIP Intercom')),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text(status, style: const TextStyle(fontSize: 18)),
            const SizedBox(height: 20),
            ElevatedButton(
              onPressed: _answerCall,
              child: const Text('Answer'),
            ),
            ElevatedButton(
              onPressed: _hangUp,
              child: const Text('Hang Up'),
            ),
          ],
        ),
      ),
    );
  }
}
