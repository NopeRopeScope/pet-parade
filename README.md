# Pet Parade

![Marching cat and duck](icon.png) **0.9.5 test build** by NopeRopeScope

Turn the pets you see in a player-owned house into a parade on your own screen. Walk a winding path with Conga, surround yourself with Circle, or let Chaos send the pets spinning.

| Conga | Circle | Chaos |
| --- | --- | --- |
| ![Conga](docs/conga.png) | ![Circle](docs/circle.png) | ![Chaos](docs/chaos.png) |

Offline preview screenshots use sample markers. In RuneLite the parade uses pet models.

## First walk

1. Enable Pet Parade and enter a house. Visit each room to pick up pets within view. The plugin remembers visible pets for the visit. It cannot read pet storage or verify ownership.
2. Walk forward to build the trail. Each pet needs another spacing interval. Choose alphabetical, reverse or seeded shuffle order.
3. Set **Hold to hide** to a key of your choice. Hold it to see and interact with the original pets. Release to resume. The parade figures have no interaction menus.
4. To restrict houses, change **House activation** and right-click the overlay to identify the visit. All houses are enabled by default. Restricted modes retain the overlay for house selection.

## Idle dance

Enable Animate followers and choose Crab Rave to temporarily turn original parade figures into dancing crabs after one second idle. Walk to restore their appearances. Regular crabs sidestep, spin and pose with their normal walk and idle cycles. Rock and sand crabs retain their dance sequence. Wave staggers the start. Original pets keep their sway in Sync and Wave. Off is the default. Only parade figures dance.

## Follower override

Original keeps the pet models. Select Uniform and choose a Uniform crab for the entire parade, or select Random and change Random seed to reshuffle the slots. The choices are crab, rock crab and sand crab. Your actual follower and the roster retain their identities. Missing models fall back to the original pet. Unavailable animation cycles can leave a figure static.

## Options and limits

- **Real pet leads** reserves room for the actual follower in Conga. It remains clickable and moves normally. Sharp turns, short trails and sudden changes in speed can still cause overlap.
- **Pause in combat** defaults on. A hit on your character or an interaction with a visible health bar pauses the parade for ten game ticks after the last signal. This can include environmental damage and can miss the start of a fight.
- **Follow outside** defaults off. Enable it before leaving an allowed house. Only remembered models appear outdoors. The next detected house resets the roster. Logout and hopping clear it. Toggle the plugin to refresh after storage changes.
- **Show counts** defaults off. Enable it for the roster and Advanced diagnostics. The roster holds up to 83 entries. Missing animations can fall back to an idle or static pose. Large formations may clip scenery.
- **Hide originals** can affect interaction with house pets. **Hide pet speech** affects overhead indicators on hidden pets. Chatbox messages stay unchanged.

## Development

Use JDK 17 and Gradle 9.9.4. Run `gradle test jar` for the tests and build, or `gradle run` to launch developer RuneLite. The first build downloads dependencies. The plugin targets Java 11. This candidate has not been approved by Plugin Hub.

## In-game checks before release

- Walk, run, turn back and pick up the real follower. Check Hydra and Quetzin at different zoom levels.
- Hold and release the hide key, switch windows and disable the plugin. Check that the originals and their menus return.
- Test combat pause and recovery, visiting another house, teleporting, hopping and logout.
- Compare frame rate and memory with the plugin disabled and enabled over an extended session.

Distributed under the [BSD 2-Clause license](LICENSE).





