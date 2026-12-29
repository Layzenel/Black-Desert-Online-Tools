[← BDO Tools](../README.en.md) · [Русский](packetProtocol.md) · **English**

# Checking the combo tracker's protocol

The maintainer tool analyzes local `.pcap` and `.pcap.gz` captures. It verifies profiles with the same decoder as the Windows tracker. Check the client region and version against the recording conditions before analyzing a capture.

## In-game diagnostics

`PktMon: protocol/v1` lines in `watch.log` contain the status, profile ID and version, reason for the transition, and stream counters.

| Status | Meaning |
|---|---|
| `AWAITING_DATA` | The tracker is waiting for network data. |
| `AWAITING_ACTOR` | Data is arriving and the local actor is still unconfirmed. |
| `HEALTHY` | The actor is confirmed and the diagnostic window found no incompatibility. |
| `SUSPECTED_DRIFT` | The stream appears incompatible and automatic step confirmation is paused. |
| `UNSUPPORTED_PROFILE` | No profile is available or the stream is persistently incompatible with the selected profile. |

Diagnostics use evidence of lost frame boundaries and unexpected lengths for known opcodes. Pauses between skills and unknown opcodes with valid headers do not trigger `SUSPECTED_DRIFT` by themselves. After losing a boundary, the decoder validates the header following a candidate action frame. If the stream ends at that frame, the action remains unconfirmed.

## Commands

Run the commands from the repository root in PowerShell.

```powershell
.\gradlew :feature:comboAssist:packetProtocol --args='inspect legacy packet-captures/baseline.pcap.gz'
.\gradlew :feature:comboAssist:packetProtocol --args='discover packet-captures/new.pcap.gz 5348,2553,2554,2549,2550,5356,3035,3036,2490,5372,5348,2553,2554,2549,2550,5357,5358,4042,5361,5359'
.\gradlew :feature:comboAssist:packetProtocol --args='compare legacy packet-captures/baseline.pcap.gz packet-captures/baseline.json legacy packet-captures/new.pcap packet-captures/new.json'
.\gradlew :feature:comboAssist:packetProtocol --args='propose legacy packet-captures/new.pcap packet-captures/new.json'
.\gradlew :feature:comboAssist:packetProtocol --args='verify packet-captures/candidate.json packet-captures/new.pcap packet-captures/new.json packet-captures/holdout.pcap packet-captures/holdout.json'
```

The file names refer to local inputs. The reader supports IPv4/TCP in classic PCAP with Ethernet, RAW, or IPv4 link types. `inspect` shows frame distributions and gaps by direction. If needed, pass the server port as the final `inspect` argument. `compare` accepts one or more sets of a profile, capture, and annotations. `propose` searches for fields within frames using the supplied header and action-flag hypothesis. `verify` checks a candidate on a separate annotated capture.

### Discovering the action format from a combo

`discover` searches for the message opcode, size and field offsets using a comma-separated sequence of 6 to 256 skill IDs. The first six steps must contain at least five distinct IDs. Only these six steps select the format. The remaining steps check it. One extra action can occur between steps in the entire sequence.

The command checks each incoming TCP session on port 8889 for a continuous frame chain using the `legacy` header. It searches messages up to 4096 bytes for adjacent little-endian u16 fields. The flag is 1 for a nonzero ID and 0 for a zero ID. The incoming data limit is 128 MiB per capture. A gap, an incomplete frame or ambiguity prevents selection.

`skills` lists all decoded IDs in arrival order, including actions from other characters. `starts` gives the zero-based indices of matching sequences. Actor attribution and profile approval require separate annotations. The command runs offline and leaves the tracker's catalog unchanged.

## Preparing the annotations

Record two independent sessions of the target version. In each, repeat different skills with one actor and the same skill with different actors. Annotate idle intervals and background actions by other actors separately. For a version comparison, run the same experiment on the baseline version. Check skill numbers and timing against an independent record of the experiment.

The example shows part of a synthetic annotation file.

```json
{
  "captureId": "synthetic-training",
  "sessionId": "synthetic-session-a",
  "connection": 1,
  "region": "synthetic",
  "version": "example-v2",
  "localActor": "local",
  "toleranceMs": 20,
  "provenance": "Synthetic timeline, aligned to first capture record",
  "firstIncomingPayload": 1,
  "episodes": [
    { "startMs": 900, "endMs": 950, "kind": "ACTION", "actor": "local", "skill": 1001 },
    { "startMs": 1100, "endMs": 1200, "kind": "IDLE" },
    { "startMs": 1600, "endMs": 1650, "kind": "ACTION", "actor": "other", "skill": 1001 }
  ]
}
```

Times are relative to the first PCAP record. Connection and incoming payload ordinals start at 1. Specify a segment that begins on a confirmed game-message boundary. The default `serverPort` is `8889`. `toleranceMs` sets the synchronization tolerance, and `provenance` describes the source of the annotations. Intervals must remain disjoint after applying the tolerance. Actor pseudonyms are scoped to a session. Field discovery requires more observations than this example contains.

## Adopting a profile

1. Check directions, frame boundaries, and gaps with `inspect`. If the header changed, establish its layout independently and supply a baseline profile with that header.
2. Run `compare` and `propose`. Use the sole matching hypothesis to fill in the `ACTION` rule in `packet-captures/candidate.json` by hand. Independently validate the action flag and the rules used to identify the local actor. If hypotheses are tied or evidence is insufficient, repeat the experiment with actions that distinguish the alternatives. Lost segments can make matching by timestamp ambiguous.
3. Run `verify` on a holdout capture with its own `captureId` and `sessionId`. Review missed and extra events, timing tolerance, and how representative the experiment was. After manual review, add the profile to the local catalog.

A profile file contains `id`, `region`, `version`, `framing`, and `rules`. In `framing`, supply `headerSize`, `length`, `opcode`, `guard`, `guardValue`, and `maxFrameSize`. For each rule, supply `kind` (`MOVEMENT`, `POSITION`, `RESOURCE`, or `ACTION`), `size`, `opcode`, `actor`, and, for an action, `skill`, `flag`, and `flagValue`. Each field definition contains `offset`, `width` in bytes, and `endian` (`LE` or `BE`). To lock the local actor, a profile must include `MOVEMENT` and at least one of `POSITION` or `RESOURCE`.

The optional `variableSizeOpcodes` array lists known opcodes with more than one valid size. Each listed opcode needs at least one exact rule. Other frame sizes with that opcode count as unrecognized frames and cannot confirm the actor or a skill.

The optional `pairedMovementOpcodes` array in a position or resource rule lists movement opcodes permitted to corroborate that signal. Each opcode needs a movement rule in the same profile and must differ from the confirmation opcode.

`verify` reports precision and recall within annotated intervals and counts events outside those intervals separately. The training and holdout recordings must both match the candidate's region and version. Changes to encryption or message semantics, or a capture missing the start of the connection, may require a new experiment and separate investigation.

Keep captures, annotations, and intermediate candidates in the local `packet-captures/` directory. Add the verified profile definition and anonymized results to the repository. Use synthetic data for public test captures.

## Profile catalog and selection

When the detected class changes, the app starts a fresh decoder. While the character's class is unknown, it uses the selected combo's class. For Striker or when no class is available, the app checks `ru-2026-12-26`, `current-movement-resource` and `legacy`. The December 26 profile was tested offline on one Striker session. The Dosa profile corroborates movement with position. The shared profile for Deadeye and Seraph corroborates movement with position or resources. Other classes use `legacy`. Actor confirmation requires two distinct opcodes.

Place `packet-profiles.json` next to `watch.log` in the selected account's `BDO Tools\comboAssist` folder. The catalog root contains `schemaVersion: 1` and a `profiles` array. Each entry contains `verified: true` and a `profile` field with the full verified profile object from the candidate file. The app reads the local catalog on each new connection. To apply an updated file to the current connection, turn combo tracking off and back on.

The tracker evaluates up to eight profiles against one PktMon stream, including built-in profiles. With multiple candidates, the tracker waits for a unique profile that confirms the local actor and one of their actions and passes two consecutive clean diagnostic windows. For a built-in profile, the first confirmed skill can wait for selection for up to one second within the same continuous stream. If multiple profiles qualify, the tracker pauses step confirmation. The `PktMon: new stream` and `PktMon: protocol/v1` lines in `watch.log` identify the class and profile. With multiple profiles, `PktMon: profile selection` shows the selection state.

The JVM property `bdotools.packetProfiles` points the tracker to a different catalog file. The `bdotools.packetProfile` property restricts tracking to a single known ID for diagnostics.
