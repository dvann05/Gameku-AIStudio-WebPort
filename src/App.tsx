import React, { useState } from 'react';
import { CharacterSelectScreen } from './components/CharacterSelectScreen';
import { GameScreen } from './components/GameScreen';
import type { PlayerSave } from './data/types';

export default function App() {
  const [activeCharacter, setActiveCharacter] = useState<PlayerSave | null>(null);

  if (!activeCharacter) {
    return <CharacterSelectScreen onSelectCharacter={setActiveCharacter} />;
  }

  return (
    <GameScreen
      key={activeCharacter.slotId}
      initialSave={activeCharacter}
      onExitToCharacterSelect={() => setActiveCharacter(null)}
    />
  );
}
